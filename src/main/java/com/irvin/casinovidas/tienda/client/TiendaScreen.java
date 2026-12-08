package com.irvin.casinovidas.tienda.client;

import com.irvin.casinovidas.slotmachine.currency.ClientBalance;
import com.irvin.casinovidas.slotmachine.currency.CoinItems;
import com.irvin.casinovidas.tienda.Oferta;
import com.irvin.casinovidas.tienda.Pago;
import com.irvin.casinovidas.tienda.TiendaComprarC2SPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Pantalla de la tienda: lista de ofertas con botón Comprar. Todo el cobro lo hace el servidor. */
public class TiendaScreen extends Screen {
    private static final int ANCHO = 320;
    private static final int FILAS = 6;
    private static final int ALTO_FILA = 26;
    private static final int CABECERA = 42;
    private static final int PIE = 30;
    private static final int ALTO = CABECERA + FILAS * ALTO_FILA + PIE;

    private final List<Oferta> ofertas;
    private final List<Button> botones = new ArrayList<>();
    private Button anterior;
    private Button siguiente;
    private int pagina = 0;

    public TiendaScreen(String titulo, List<Oferta> ofertas) {
        super(Component.literal(titulo));
        this.ofertas = ofertas;
    }

    private int left() { return (width - ANCHO) / 2; }
    private int top() { return (height - ALTO) / 2; }
    private int paginas() { return Math.max(1, (ofertas.size() + FILAS - 1) / FILAS); }

    @Override
    protected void init() {
        botones.clear();
        int left = left();
        int top = top();
        int ini = pagina * FILAS;
        for (int i = 0; i < FILAS; i++) {
            int idx = ini + i;
            if (idx >= ofertas.size()) break;
            Button b = Button.builder(Component.translatable("gui.casinovidas.tienda.comprar"),
                            btn -> PacketDistributor.sendToServer(new TiendaComprarC2SPayload(idx)))
                    .bounds(left + 250, top + CABECERA + i * ALTO_FILA + 3, 60, 20).build();
            botones.add(b);
            addRenderableWidget(b);
        }
        int yPie = top + CABECERA + FILAS * ALTO_FILA + 6;
        anterior = Button.builder(Component.literal("<"), b -> cambiarPagina(-1))
                .bounds(left + 10, yPie, 20, 20).build();
        siguiente = Button.builder(Component.literal(">"), b -> cambiarPagina(1))
                .bounds(left + ANCHO - 30, yPie, 20, 20).build();
        anterior.active = pagina > 0;
        siguiente.active = pagina < paginas() - 1;
        addRenderableWidget(anterior);
        addRenderableWidget(siguiente);
        actualizarBotones();
    }

    private void cambiarPagina(int d) {
        pagina = Math.max(0, Math.min(paginas() - 1, pagina + d));
        rebuildWidgets();
    }

    @Override
    public void tick() {
        super.tick();
        actualizarBotones();
    }

    private void actualizarBotones() {
        long digital = ClientBalance.get();
        int fisicas = contarFisicas();
        int ini = pagina * FILAS;
        for (int i = 0; i < botones.size(); i++) {
            Oferta o = ofertas.get(ini + i);
            botones.get(i).active = o.puede(digital, fisicas, contarCosto(o));
        }
    }

    private int contarFisicas() {
        return contar(s -> s.is(CoinItems.COIN.get()));
    }

    private int contarCosto(Oferta o) {
        if (o.itemCosto().isEmpty()) return 0;
        return contar(s -> ItemStack.isSameItemSameComponents(s, o.itemCosto()));
    }

    private int contar(Predicate<ItemStack> pred) {
        if (minecraft == null || minecraft.player == null) return 0;
        Container inv = minecraft.player.getInventory();
        int n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && pred.test(s)) n += s.getCount();
        }
        return n;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        int l = left();
        int t = top();
        g.fill(l - 2, t - 2, l + ANCHO + 2, t + ALTO + 2, 0xFF000000);
        g.fill(l, t, l + ANCHO, t + ALTO, 0xFF2B2B2B);
        g.fill(l, t + CABECERA - 3, l + ANCHO, t + CABECERA - 2, 0xFF555555);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int l = left();
        int t = top();

        g.drawCenteredString(font, title, width / 2, t + 6, 0xFFFFFF);
        g.drawString(font, Component.translatable("gui.casinovidas.tienda.saldo", String.format("%,d", ClientBalance.get())),
                l + 10, t + 22, 0xFFD700, true);
        Component fis = Component.translatable("gui.casinovidas.tienda.fisicas", contarFisicas());
        g.drawString(font, fis, l + ANCHO - 10 - font.width(fis), t + 22, 0xFFD700, true);

        ItemStack moneda = new ItemStack(CoinItems.COIN.get());
        ItemStack tooltip = ItemStack.EMPTY;
        int ini = pagina * FILAS;
        for (int i = 0; i < FILAS; i++) {
            int idx = ini + i;
            if (idx >= ofertas.size()) break;
            Oferta o = ofertas.get(idx);
            int y = t + CABECERA + i * ALTO_FILA;

            // Resultado
            ItemStack res = o.resultado();
            g.renderItem(res, l + 10, y + 5);
            g.renderItemDecorations(font, res, l + 10, y + 5);
            Component nombre = res.getHoverName();
            g.drawString(font, font.plainSubstrByWidth(nombre.getString(), 120), l + 32, y + 4, 0xFFFFFF, false);
            if (o.pago() != Pago.AMBAS) {
                Component solo = Component.translatable(o.pago() == Pago.DIGITAL
                        ? "gui.casinovidas.tienda.solo_digital" : "gui.casinovidas.tienda.solo_fisica");
                g.drawString(font, solo, l + 32, y + 14, 0x999999, false);
            }
            if (sobre(mouseX, mouseY, l + 10, y + 5)) tooltip = res;

            // Precio en monedas
            int x = l + 160;
            if (o.monedas() > 0) {
                g.renderItem(moneda, x, y + 5);
                g.drawString(font, String.format("%,d", o.monedas()), x + 18, y + 9, 0xFFD700, true);
                x += 18 + font.width(String.format("%,d", o.monedas())) + 6;
            }
            // Item extra (trueque)
            if (!o.itemCosto().isEmpty()) {
                if (o.monedas() > 0) {
                    g.drawString(font, "+", x - 3, y + 9, 0xAAAAAA, false);
                    x += 8;
                }
                g.renderItem(o.itemCosto(), x, y + 5);
                g.renderItemDecorations(font, o.itemCosto(), x, y + 5);
                if (sobre(mouseX, mouseY, x, y + 5)) tooltip = o.itemCosto();
            }
        }

        Component pag = Component.translatable("gui.casinovidas.tienda.pagina", pagina + 1, paginas());
        g.drawCenteredString(font, pag, width / 2, t + CABECERA + FILAS * ALTO_FILA + 12, 0xAAAAAA);

        if (!tooltip.isEmpty()) g.renderTooltip(font, tooltip, mouseX, mouseY);
    }

    private static boolean sobre(int mx, int my, int x, int y) {
        return mx >= x && mx < x + 16 && my >= y && my < y + 16;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
