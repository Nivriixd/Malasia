package dev.vitral.immersivescreens;

import java.util.Locale;

public final class Targets {
   private static final String SPRITES = "textures/gui/sprites/";
   public static final String GUI_ATLAS = "minecraft:textures/atlas/gui.png";
   private static final Targets.Part[] P_INVENTORY = new Targets.Part[]{Targets.Part.INVENTORY};
   private static final Targets.Part[] P_CONTAINERS = new Targets.Part[]{Targets.Part.CONTAINERS};
   private static final Targets.Part[] P_WORKSTATIONS = new Targets.Part[]{Targets.Part.WORKSTATIONS};
   private static final Targets.Part[] P_OTHER_MODS = new Targets.Part[]{Targets.Part.OTHER_MODS};
   private static final Targets.Part[] P_MENUS = new Targets.Part[]{Targets.Part.MENUS};
   private static final Targets.Part[] P_HOTBAR = new Targets.Part[]{Targets.Part.HOTBAR};
   private static final Targets.Part[] P_HUD_ICONS = new Targets.Part[]{Targets.Part.HUD_ICONS};
   private static final Targets.Part[] P_TOOLTIPS = new Targets.Part[]{Targets.Part.TOOLTIPS};
   private static final Targets.Part[] P_RECIPE_BOOK = new Targets.Part[]{Targets.Part.INVENTORY, Targets.Part.WORKSTATIONS};
   private static final Targets.Part[] P_ANY_SLOTS = new Targets.Part[]{Targets.Part.INVENTORY, Targets.Part.CONTAINERS, Targets.Part.WORKSTATIONS};
   private static final Targets.Part[] P_SLOT = new Targets.Part[]{Targets.Part.CONTAINERS, Targets.Part.MENUS};

   private Targets() {
   }

   public static String pathOfSprite(String spritePath) {
      return "textures/gui/sprites/" + spritePath + ".png";
   }

   public static Targets.Kind spriteKind(String atlas, String namespace, String spritePath) {
      return !"minecraft:textures/atlas/gui.png".equals(atlas) ? Targets.Kind.NONE : kind(namespace, pathOfSprite(spritePath));
   }

   public static Targets.Kind kind(String namespace, String path) {
      if (path == null || !path.endsWith(".png") || "immersivescreens".equals(namespace)) {
         return Targets.Kind.NONE;
      }

      if (!"minecraft".equals(namespace)) {
         return path.startsWith("textures/gui/") && !path.contains("/title/") && !path.contains("/icon") ? Targets.Kind.PANEL : Targets.Kind.NONE;
      }

      if (path.startsWith("textures/gui/container/")) {
         return Targets.Kind.PANEL;
      }

      switch (path) {
         case "textures/gui/menu_background.png":
         case "textures/gui/inworld_menu_background.png":
         case "textures/gui/menu_list_background.png":
         case "textures/gui/inworld_menu_list_background.png":
         case "textures/gui/header_separator.png":
         case "textures/gui/footer_separator.png":
         case "textures/gui/inworld_header_separator.png":
         case "textures/gui/inworld_footer_separator.png":
         case "textures/gui/tab_header_background.png":
            return Targets.Kind.MENU_BG;
         case "textures/gui/recipe_book.png":
            return Targets.Kind.PANEL;
         default:
            if (!path.startsWith("textures/gui/sprites/")) {
               return Targets.Kind.NONE;
            } else {
               String s = path.substring("textures/gui/sprites/".length(), path.length() - 4);
               return spriteKind(s);
            }
      }
   }

   static Targets.Kind spriteKind(String s) {
      if (s.equals("container/furnace/lit_progress") || s.equals("container/smoker/lit_progress") || s.equals("container/blast_furnace/lit_progress")) {
         return Targets.Kind.CLEAR;
      }

      if (s.endsWith("/burn_progress")) {
         return Targets.Kind.PROGRESS;
      }

      if (s.equals("container/slot_highlight_back") || s.equals("container/slot_highlight_front")) {
         return Targets.Kind.HILITE;
      }

      if (s.startsWith("container/slot/")) {
         return Targets.Kind.GHOST;
      }

      if (s.equals("container/anvil/text_field") || s.equals("container/anvil/text_field_disabled")) {
         return Targets.Kind.TEXT_FIELD;
      }

      if (s.startsWith("container/") || s.startsWith("recipe_book/")) {
         return Targets.Kind.PANEL;
      }

      if (s.startsWith("widget/")) {
         String w = s.substring(7);

         return switch (w) {
            case "button", "realms_button", "checkbox", "checkbox_selected", "cross_button", "locked_button", "unlocked_button", "page_backward", "page_forward", "scroller" -> Targets.Kind.BUTTON;
            case "button_highlighted", "realms_button_highlighted", "checkbox_highlighted", "checkbox_selected_highlighted", "cross_button_highlighted", "locked_button_highlighted", "unlocked_button_highlighted", "page_backward_highlighted", "page_forward_highlighted" -> Targets.Kind.BUTTON_HI;
            case "button_disabled", "realms_button_disabled", "locked_button_disabled", "unlocked_button_disabled", "scroller_background" -> Targets.Kind.BUTTON_OFF;
            case "slider" -> Targets.Kind.SLIDER;
            case "slider_highlighted" -> Targets.Kind.SLIDER_HI;
            case "slider_handle" -> Targets.Kind.HANDLE;
            case "slider_handle_highlighted" -> Targets.Kind.HANDLE_HI;
            case "text_field" -> Targets.Kind.TEXT_FIELD;
            case "text_field_highlighted" -> Targets.Kind.TEXT_FIELD_HI;
            case "tab", "tab_highlighted", "tab_selected", "tab_selected_highlighted", "slot_frame" -> Targets.Kind.PANEL;
            default -> Targets.Kind.NONE;
         };
      } else {
         if (s.equals("tooltip/background")) {
            return Targets.Kind.TOOLTIP_BG;
         }

         if (s.equals("tooltip/frame")) {
            return Targets.Kind.TOOLTIP_FRAME;
         }

         if (s.startsWith("hud/")) {
            String h = s.substring(4);

            return switch (h) {
               case "hotbar", "hotbar_offhand_left", "hotbar_offhand_right" -> Targets.Kind.HOTBAR;
               case "hotbar_selection" -> Targets.Kind.HOTBAR_SEL;
               case "experience_bar_background" -> Targets.Kind.XP_BG;
               case "experience_bar_progress" -> Targets.Kind.XP_FILL;
               case "heart/full", "heart/half", "heart/full_blinking", "heart/half_blinking" -> Targets.Kind.HEART;
               case "heart/container", "heart/container_blinking" -> Targets.Kind.HEART_EMPTY;
               case "food_full", "food_half" -> Targets.Kind.FOOD;
               case "food_empty" -> Targets.Kind.FOOD_EMPTY;
               default -> Targets.Kind.NONE;
            };
         } else {
            return !s.startsWith("pause_menu/")
                  && !s.startsWith("social_interactions/")
                  && !s.startsWith("world_list/")
                  && !s.startsWith("server_list/")
                  && !s.startsWith("statistics/")
                  && !s.startsWith("advancements/")
                  && !s.startsWith("toast/")
                  && !s.startsWith("popup/")
                  && !s.startsWith("transferable_list/")
                  && !s.startsWith("dialog/")
                  && !s.startsWith("notification/")
               ? Targets.Kind.NONE
               : Targets.Kind.PANEL;
         }
      }
   }

   public static Targets.Part[] parts(String namespace, String path) {
      if (path == null) {
         return P_MENUS;
      }

      if (!"minecraft".equals(namespace)) {
         return P_OTHER_MODS;
      }

      String s;
      if (path.startsWith("textures/gui/sprites/")) {
         s = path.substring("textures/gui/sprites/".length());
      } else {
         if (!path.startsWith("textures/gui/")) {
            return P_MENUS;
         }

         s = path.substring("textures/gui/".length());
      }

      if (s.endsWith(".png")) {
         s = s.substring(0, s.length() - 4);
      }

      if (s.startsWith("tooltip/") || s.startsWith("container/bundle")) {
         return P_TOOLTIPS;
      } else if (s.startsWith("hud/hotbar")) {
         return P_HOTBAR;
      } else if (s.startsWith("hud/")) {
         return P_HUD_ICONS;
      } else if (s.equals("recipe_book") || s.startsWith("recipe_book/")) {
         return P_RECIPE_BOOK;
      } else if (s.equals("container/slot")) {
         return P_SLOT;
      } else if (s.startsWith("container/slot_highlight") || s.startsWith("container/slot/") || s.startsWith("container/inventory/effect")) {
         return P_ANY_SLOTS;
      } else if (s.equals("container/inventory") || s.startsWith("container/inventory/") || s.startsWith("container/creative_inventory")) {
         return P_INVENTORY;
      } else if (s.equals("container/generic_54")
         || s.startsWith("container/generic_54/")
         || s.startsWith("container/shulker_box")
         || s.startsWith("container/hopper")
         || s.startsWith("container/dispenser")
         || s.startsWith("container/horse")
         || s.startsWith("container/llama")
         || s.startsWith("container/nautilus")
         || s.startsWith("container/camel")
         || s.startsWith("container/mount")) {
         return P_CONTAINERS;
      } else if (s.startsWith("container/stats_icons") || s.startsWith("container/gamemode_switcher")) {
         return P_MENUS;
      } else {
         return s.startsWith("container/") ? P_WORKSTATIONS : P_MENUS;
      }
   }

   public static boolean greyOnly(Targets.Kind kind) {
      return switch (kind) {
         case PANEL, GHOST, MENU_BG -> true;
         default -> false;
      };
   }

   public static boolean horizontal(Targets.Kind kind) {
      return kind == Targets.Kind.XP_FILL || kind == Targets.Kind.PROGRESS;
   }

   public enum Kind {
      NONE,
      PANEL,
      GHOST,
      BUTTON,
      BUTTON_HI,
      BUTTON_OFF,
      SLIDER,
      SLIDER_HI,
      HANDLE,
      HANDLE_HI,
      TEXT_FIELD,
      TEXT_FIELD_HI,
      MENU_BG,
      HOTBAR,
      HOTBAR_SEL,
      XP_BG,
      XP_FILL,
      HEART,
      HEART_EMPTY,
      FOOD,
      FOOD_EMPTY,
      ARMOR,
      TOOLTIP_BG,
      TOOLTIP_FRAME,
      HILITE,
      CLEAR,
      PROGRESS;
   }

   public enum Part {
      INVENTORY("themeInventory"),
      CONTAINERS("themeContainers"),
      WORKSTATIONS("themeWorkstations"),
      OTHER_MODS("themeOtherMods"),
      MENUS("themeMenus"),
      LOADING("themeLoading"),
      HOTBAR("themeHotbar"),
      HUD_ICONS("themeHudIcons"),
      TOOLTIPS("themeTooltips");

      public final String key;

      Part(String key) {
         this.key = key;
      }

      public String id() {
         return this.name().toLowerCase(Locale.ROOT);
      }
   }
}
