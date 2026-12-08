package dev.vitral.immersivescreens;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public enum Theme {
   HALLOWEEN("halloween") {
      @Override
      void fill(Map<Targets.Kind, Pixels.Ramp> r) {
         r.put(
            Targets.Kind.PANEL,
            Pixels.Ramp.of(
               0.0F,
               -16120818,
               -16120818,
               0.22F,
               -15595494,
               -15858156,
               0.33F,
               -14742231,
               -15267297,
               0.55F,
               -15398371,
               -15727078,
               0.78F,
               -12969400,
               -14544852,
               1.0F,
               -8766326,
               -10868122
            )
         );
         r.put(Targets.Kind.GHOST, Pixels.Ramp.flat(0.0F, -932563848, 1.0F, -932563848));
         r.put(
            Targets.Kind.BUTTON,
            Pixels.Ramp.of(0.0F, -30177, -2068465, 0.33F, -14020042, -14808024, 0.44F, -12969912, -14413778, 0.67F, -9816968, -10868122, 1.0F, -11654, -11654)
         );
         r.put(Targets.Kind.BUTTON_HI, Pixels.Ramp.of(0.36F, -8771066, -9821692, 0.46F, -5224438, -7457272, 0.69F, -2065888, -3645414, 1.0F, -11654, -11654));
         r.put(Targets.Kind.BUTTON_OFF, Pixels.Ramp.flat(0.0F, -11918248, 0.17F, -14939100, 0.5F, -14020042));
         r.put(Targets.Kind.SLIDER, Pixels.Ramp.of(0.0F, -30177, -2068465, 0.17F, -13888456, -15070686, 0.5F, -12969912, -14413778));
         r.put(Targets.Kind.SLIDER_HI, Pixels.Ramp.of(0.0F, -11654, -11654, 0.17F, -12969912, -14413778, 1.0F, -11654, -11654));
         r.put(Targets.Kind.HANDLE, Pixels.Ramp.of(0.0F, -11920890, -11920890, 0.34F, -3911158, -5750774, 0.44F, -24512, -2596854, 0.67F, -11654, -16288));
         r.put(Targets.Kind.HANDLE_HI, Pixels.Ramp.of(0.34F, -2596854, -3911158, 0.46F, -20400, -30177, 0.69F, -8032, -11654, 1.0F, -2864, -2864));
         r.put(Targets.Kind.TEXT_FIELD, Pixels.Ramp.flat(0.0F, -15596006, 0.63F, -30177, 1.0F, -11654));
         r.put(Targets.Kind.TEXT_FIELD_HI, Pixels.Ramp.flat(0.0F, -15596006, 0.63F, -20400, 1.0F, -6488));
         r.put(Targets.Kind.MENU_BG, Pixels.Ramp.flat(0.0F, -14021064, 1.0F, -10868122));
         r.put(Targets.Kind.HOTBAR, Pixels.Ramp.flat(0.0F, -14020042, 0.13F, -14808536, 0.37F, -11918248, 0.5F, -10868122, 0.58F, -9816968));
         r.put(Targets.Kind.HOTBAR_SEL, Pixels.Ramp.flat(0.0F, -10872312, 0.37F, -3911158, 0.67F, -30177, 0.88F, -20416, 1.0F, -8054));
         r.put(Targets.Kind.XP_BG, Pixels.Ramp.flat(0.0F, -15596006, 0.3F, -14020042, 1.0F, -10868122));
         r.put(Targets.Kind.XP_FILL, Pixels.Ramp.of(0.0F, -12972464, -10872312, 0.45F, -6669616, -30177, 1.0F, -2051841, -8054));
         r.put(Targets.Kind.HEART, Pixels.Ramp.flat(0.0F, -15071200, 0.15F, -8771066, 0.3F, -2072564, 0.45F, -30177, 0.7F, -11654, 1.0F, -3904));
         r.put(Targets.Kind.HEART_EMPTY, Pixels.Ramp.flat(0.0F, -15071200, 0.2F, -14020042, 1.0F, -3624740));
         r.put(Targets.Kind.FOOD, Pixels.Ramp.flat(0.0F, -15071200, 0.25F, -9823600, 0.45F, -4957472, 0.8F, -990977));
         r.put(Targets.Kind.FOOD_EMPTY, Pixels.Ramp.flat(0.0F, -15071200, 0.3F, -14020042, 1.0F, -11918248));
         r.put(Targets.Kind.TOOLTIP_BG, Pixels.Ramp.flat(0.0F, -266729440, 1.0F, -265678282));
         r.put(Targets.Kind.TOOLTIP_FRAME, Pixels.Ramp.of(0.0F, -30177, -3911158, 1.0F, -11654, -30177));
         r.put(Targets.Kind.HILITE, Pixels.Ramp.flat(0.0F, -29656, 1.0F, -24512));
         r.put(Targets.Kind.PROGRESS, Pixels.Ramp.of(0.0F, -12972464, -10872312, 0.5F, -6669616, -30177, 1.0F, -5222160, -24528));
      }
   },
   HOLOGRAM("hologram") {
      @Override
      void fill(Map<Targets.Kind, Pixels.Ramp> r) {
         r.put(
            Targets.Kind.PANEL,
            Pixels.Ramp.of(
               0.0F,
               -435538608,
               -435538608,
               0.22F,
               -1334252545,
               -1604265744,
               0.33F,
               -938853796,
               -938987958,
               0.55F,
               -1777583008,
               -1777717168,
               0.78F,
               -938990016,
               -939255768,
               1.0F,
               2052055295,
               1716510975
            )
         );
         r.put(Targets.Kind.GHOST, Pixels.Ramp.flat(0.0F, 2018500863, 1.0F, 2018500863));
         r.put(
            Targets.Kind.BUTTON,
            Pixels.Ramp.of(
               0.0F,
               -11542273,
               -13649690,
               0.33F,
               -1441908138,
               -1442173370,
               0.44F,
               -1441509266,
               -1441908138,
               0.67F,
               -1104508232,
               -1105236070,
               1.0F,
               -1507329,
               -1507329
            )
         );
         r.put(
            Targets.Kind.BUTTON_HI,
            Pixels.Ramp.of(0.36F, -435268488, -435534750, 0.46F, -434868582, -435201408, 0.69F, -594546433, -596647688, 1.0F, -1507329, -1507329)
         );
         r.put(Targets.Kind.BUTTON_OFF, Pixels.Ramp.flat(0.0F, -1608557960, 0.17F, -1945757654, 0.5F, -1945491392));
         r.put(Targets.Kind.SLIDER, Pixels.Ramp.of(0.0F, -11542273, -13649690, 0.17F, -1777717176, -1777916872, 0.5F, -1609281426, -1609680298));
         r.put(Targets.Kind.SLIDER_HI, Pixels.Ramp.of(0.0F, -1507329, -1507329, 0.17F, -1441908138, -1442173370, 1.0F, -1507329, -1507329));
         r.put(
            Targets.Kind.HANDLE,
            Pixels.Ramp.of(0.0F, -16108208, -16108208, 0.34F, -14702368, -15036480, 0.44F, -11542273, -13649690, 0.67F, -4196609, -7343873)
         );
         r.put(Targets.Kind.HANDLE_HI, Pixels.Ramp.of(0.34F, -11542273, -13649690, 0.46F, -7343873, -11542273, 0.69F, -1507329, -4196609, 1.0F, -1, -1));
         r.put(Targets.Kind.TEXT_FIELD, Pixels.Ramp.flat(0.0F, -603711448, 0.63F, -11542273, 1.0F, -1507329));
         r.put(Targets.Kind.TEXT_FIELD_HI, Pixels.Ramp.flat(0.0F, -603711448, 0.63F, -7343873, 1.0F, -1));
         r.put(Targets.Kind.MENU_BG, Pixels.Ramp.flat(0.0F, -16642018, 1.0F, -16044982));
         r.put(Targets.Kind.HOTBAR, Pixels.Ramp.flat(0.0F, -938855088, 0.13F, 2013936740, 0.37F, -934289153, 0.5F, -596055041, 0.58F, -423627009));
         r.put(Targets.Kind.HOTBAR_SEL, Pixels.Ramp.flat(0.0F, -16108208, 0.37F, -14702368, 0.67F, -11542273, 0.88F, -4196609, 1.0F, -1));
         r.put(Targets.Kind.XP_BG, Pixels.Ramp.flat(0.0F, -938853276, 0.3F, -938987958, 1.0F, -937463910));
         r.put(Targets.Kind.XP_FILL, Pixels.Ramp.of(0.0F, -16102790, -14702368, 0.45F, -11542273, -7343873, 1.0F, -1507329, -1));
         r.put(Targets.Kind.HEART, Pixels.Ramp.flat(0.0F, -16108208, 0.3F, -15036480, 0.45F, -11542273, 0.8F, -1507329));
         r.put(Targets.Kind.HEART_EMPTY, Pixels.Ramp.flat(0.0F, -16108208, 0.2F, -15981514, 1.0F, -4196609));
         r.put(Targets.Kind.FOOD, Pixels.Ramp.flat(0.0F, -16108208, 0.25F, -13984564, 0.45F, -8394497, 0.8F, -1507329));
         r.put(Targets.Kind.FOOD_EMPTY, Pixels.Ramp.flat(0.0F, -16108208, 0.3F, -15981514, 1.0F, -14722440));
         r.put(Targets.Kind.TOOLTIP_BG, Pixels.Ramp.flat(0.0F, -234612696, 1.0F, -234346944));
         r.put(Targets.Kind.TOOLTIP_FRAME, Pixels.Ramp.of(0.0F, -11542273, -14702368, 1.0F, -1507329, -11542273));
         r.put(Targets.Kind.HILITE, Pixels.Ramp.flat(0.0F, -8852481, 1.0F, -4196609));
         r.put(Targets.Kind.PROGRESS, Pixels.Ramp.of(0.0F, -16102790, -14702368, 0.5F, -11542273, -4196609, 1.0F, -1507329, -1));
      }
   },
   WINTER("winter") {
      @Override
      void fill(Map<Targets.Kind, Pixels.Ramp> r) {
         r.put(
            Targets.Kind.PANEL,
            Pixels.Ramp.of(
               0.0F,
               -16115154,
               -16115154,
               0.22F,
               -15784640,
               -15982794,
               0.33F,
               -15254946,
               -15585201,
               0.55F,
               -15849660,
               -16048072,
               0.78F,
               -14726539,
               -15320996,
               1.0F,
               -4200705,
               -5711617
            )
         );
         r.put(Targets.Kind.GHOST, Pixels.Ramp.flat(0.0F, -928458497, 1.0F, -928458497));
         r.put(
            Targets.Kind.BUTTON,
            Pixels.Ramp.of(0.0F, -2100225, -4661510, 0.33F, -15453098, -15717302, 0.44F, -14924176, -15320482, 0.67F, -12814168, -13605233, 1.0F, -1, -1)
         );
         r.put(Targets.Kind.BUTTON_HI, Pixels.Ramp.of(0.36F, -8778216, -10089964, 0.46F, -5761505, -7466469, 0.69F, -2078648, -3655624, 1.0F, -2848, -2848));
         r.put(Targets.Kind.BUTTON_OFF, Pixels.Ramp.flat(0.0F, -14008232, 0.17F, -15851984, 0.5F, -15325124));
         r.put(Targets.Kind.SLIDER, Pixels.Ramp.of(0.0F, -2100225, -4661510, 0.17F, -15585201, -15849660, 0.5F, -14924176, -15320482));
         r.put(Targets.Kind.SLIDER_HI, Pixels.Ramp.of(0.0F, -1, -1, 0.17F, -14924176, -15320482, 1.0F, -1, -1));
         r.put(Targets.Kind.HANDLE, Pixels.Ramp.of(0.0F, -10876398, -10876398, 0.34F, -4710358, -6678494, 0.44F, -1554352, -3657670, 0.67F, -12080, -18248));
         r.put(Targets.Kind.HANDLE_HI, Pixels.Ramp.of(0.34F, -3657670, -4710358, 0.46F, -38288, -1554352, 0.69F, -7968, -12080, 1.0F, -1, -1));
         r.put(Targets.Kind.TEXT_FIELD, Pixels.Ramp.flat(0.0F, -16247256, 0.63F, -7354128, 1.0F, -1378561));
         r.put(Targets.Kind.TEXT_FIELD_HI, Pixels.Ramp.flat(0.0F, -16247256, 0.63F, -4200705, 1.0F, -1));
         r.put(Targets.Kind.MENU_BG, Pixels.Ramp.flat(0.0F, -15981504, 1.0F, -14001528));
         r.put(Targets.Kind.HOTBAR, Pixels.Ramp.flat(0.0F, -15585201, 0.13F, -16048072, 0.37F, -14001528, 0.5F, -10841920, 0.58F, -4200705));
         r.put(Targets.Kind.HOTBAR_SEL, Pixels.Ramp.flat(0.0F, -10876398, 0.37F, -4710358, 0.67F, -1554352, 0.88F, -11654, 1.0F, -2864));
         r.put(Targets.Kind.XP_BG, Pixels.Ramp.flat(0.0F, -16247256, 0.3F, -15585201, 1.0F, -14001528));
         r.put(Targets.Kind.XP_FILL, Pixels.Ramp.of(0.0F, -15836630, -8758768, 0.45F, -13715366, -1527760, 1.0F, -4653112, -3920));
         r.put(Targets.Kind.HEART, Pixels.Ramp.flat(0.0F, -14022640, 0.15F, -8778216, 0.3F, -3662294, 0.45F, -1556406, 0.7F, -25958, 1.0F, -1));
         r.put(Targets.Kind.HEART_EMPTY, Pixels.Ramp.flat(0.0F, -16115154, 0.2F, -15585201, 1.0F, -4200705));
         r.put(Targets.Kind.FOOD, Pixels.Ramp.flat(0.0F, -14019574, 0.25F, -8765926, 0.45F, -4163528, 0.8F, -8016));
         r.put(Targets.Kind.FOOD_EMPTY, Pixels.Ramp.flat(0.0F, -16115154, 0.3F, -15585201, 1.0F, -14001528));
         r.put(Targets.Kind.TOOLTIP_BG, Pixels.Ramp.flat(0.0F, -267773394, 1.0F, -267243440));
         r.put(Targets.Kind.TOOLTIP_FRAME, Pixels.Ramp.of(0.0F, -1556406, -13715366, 1.0F, -1, -4200705));
         r.put(Targets.Kind.HILITE, Pixels.Ramp.flat(0.0F, -5710593, 1.0F, -2034433));
         r.put(Targets.Kind.PROGRESS, Pixels.Ramp.of(0.0F, -8778216, -15836630, 0.5F, -1556406, -13715366, 1.0F, -16192, -4128816));
      }
   },
   SPACE("space") {
      @Override
      void fill(Map<Targets.Kind, Pixels.Ramp> r) {
         r.put(
            Targets.Kind.PANEL,
            Pixels.Ramp.of(
               0.0F,
               -16382950,
               -16382950,
               0.22F,
               -15988696,
               -16120288,
               0.33F,
               -15068096,
               -15462604,
               0.55F,
               -15857108,
               -16054236,
               0.78F,
               -14542254,
               -15462858,
               1.0F,
               -7701249,
               -9807144
            )
         );
         r.put(Targets.Kind.GHOST, Pixels.Ramp.flat(0.0F, -1064665857, 1.0F, -1064665857));
         r.put(
            Targets.Kind.BUTTON,
            Pixels.Ramp.of(
               0.0F, -5730049, -8756512, 0.33F, -15331272, -15594448, 0.44F, -14411178, -15068604, 0.67F, -11912550, -12833148, 1.0F, -1186049, -1186049
            )
         );
         r.put(Targets.Kind.BUTTON_HI, Pixels.Ramp.of(0.36F, -12972454, -13628852, 0.46F, -9822304, -11265910, 0.69F, -4165377, -5744400, 1.0F, -3841, -3841));
         r.put(Targets.Kind.BUTTON_OFF, Pixels.Ramp.flat(0.0F, -14015416, 0.17F, -15988194, 0.5F, -15396308));
         r.put(Targets.Kind.SLIDER, Pixels.Ramp.of(0.0F, -5730049, -8756512, 0.17F, -15462604, -15857108, 0.5F, -14411178, -15068604));
         r.put(Targets.Kind.SLIDER_HI, Pixels.Ramp.of(0.0F, -1186049, -1186049, 0.17F, -14411178, -15068604, 1.0F, -1186049, -1186049));
         r.put(
            Targets.Kind.HANDLE, Pixels.Ramp.of(0.0F, -15070662, -15070662, 0.34F, -9815344, -10868040, 0.44F, -6262529, -7710480, 0.67F, -1648385, -3097345)
         );
         r.put(Targets.Kind.HANDLE_HI, Pixels.Ramp.of(0.34F, -7710480, -9815344, 0.46F, -4154113, -6262529, 0.69F, -988929, -1648385, 1.0F, -1, -1));
         r.put(Targets.Kind.TEXT_FIELD, Pixels.Ramp.flat(0.0F, -16382950, 0.63F, -7701249, 1.0F, -2305281));
         r.put(Targets.Kind.TEXT_FIELD_HI, Pixels.Ramp.flat(0.0F, -16382950, 0.63F, -4675329, 1.0F, -1));
         r.put(Targets.Kind.MENU_BG, Pixels.Ramp.flat(0.0F, -16317156, 1.0F, -14016672));
         r.put(Targets.Kind.HOTBAR, Pixels.Ramp.flat(0.0F, -15068096, 0.13F, -16054236, 0.37F, -12964736, 0.5F, -10860368, 0.58F, -5730049));
         r.put(Targets.Kind.HOTBAR_SEL, Pixels.Ramp.flat(0.0F, -15070662, 0.37F, -9815344, 0.67F, -6262529, 0.88F, -8394497, 1.0F, -1));
         r.put(Targets.Kind.XP_BG, Pixels.Ramp.flat(0.0F, -16382950, 0.3F, -15068096, 1.0F, -12964736));
         r.put(Targets.Kind.XP_FILL, Pixels.Ramp.of(0.0F, -16106902, -11924886, 0.45F, -12596993, -3124993, 1.0F, -2557697, -9985));
         r.put(Targets.Kind.HEART, Pixels.Ramp.flat(0.0F, -15071200, 0.15F, -9826742, 0.3F, -4183414, 0.45F, -1027920, 0.7F, -22304, 1.0F, -3841));
         r.put(Targets.Kind.HEART_EMPTY, Pixels.Ramp.flat(0.0F, -16382950, 0.2F, -15068096, 1.0F, -3622657));
         r.put(Targets.Kind.FOOD, Pixels.Ramp.flat(0.0F, -15069690, 0.25F, -7714288, 0.45F, -1531856, 0.8F, -3904));
         r.put(Targets.Kind.FOOD_EMPTY, Pixels.Ramp.flat(0.0F, -16382950, 0.3F, -15068096, 1.0F, -12964736));
         r.put(Targets.Kind.TOOLTIP_BG, Pixels.Ramp.flat(0.0F, -267778524, 1.0F, -266726336));
         r.put(Targets.Kind.TOOLTIP_FRAME, Pixels.Ramp.of(0.0F, -5730049, -12596993, 1.0F, -1186049, -5730049));
         r.put(Targets.Kind.HILITE, Pixels.Ramp.flat(0.0F, -4675329, 1.0F, -2041601));
         r.put(Targets.Kind.PROGRESS, Pixels.Ramp.of(0.0F, -16106902, -11924886, 0.5F, -12596993, -3124993, 1.0F, -2557697, -9985));
      }
   },
   ARCADE("arcade") {
      @Override
      void fill(Map<Targets.Kind, Pixels.Ramp> r) {
         r.put(
            Targets.Kind.PANEL,
            Pixels.Ramp.of(
               0.0F,
               -16448230,
               -16448230,
               0.22F,
               -14022080,
               -14546886,
               0.33F,
               -5234566,
               -7333784,
               0.55F,
               -16119254,
               -16250844,
               0.78F,
               -15329718,
               -15724488,
               1.0F,
               -16718337,
               -16729888
            )
         );
         r.put(Targets.Kind.GHOST, Pixels.Ramp.flat(0.0F, -1325445200, 1.0F, -1325445200));
         r.put(
            Targets.Kind.BUTTON,
            Pixels.Ramp.of(0.0F, -53624, -2092944, 0.33F, -15724492, -15987668, 0.44F, -15066544, -15461312, 0.67F, -12961120, -13619062, 1.0F, -7859, -7859)
         );
         r.put(Targets.Kind.BUTTON_HI, Pixels.Ramp.of(0.36F, -16115072, -16247702, 0.46F, -14729264, -15191888, 0.69F, -10843393, -11897616, 1.0F, -1, -1));
         r.put(Targets.Kind.BUTTON_OFF, Pixels.Ramp.flat(0.0F, -12961200, 0.17F, -15987684, 0.5F, -15329752));
         r.put(Targets.Kind.SLIDER, Pixels.Ramp.of(0.0F, -53624, -2092944, 0.17F, -15724492, -16119254, 0.5F, -15066544, -15461312));
         r.put(Targets.Kind.SLIDER_HI, Pixels.Ramp.of(0.0F, -7859, -7859, 0.17F, -15066544, -15461312, 1.0F, -7859, -7859));
         r.put(Targets.Kind.HANDLE, Pixels.Ramp.of(0.0F, -10860032, -10860032, 0.34F, -3104768, -5208064, 0.44F, -7859, -997344, 0.67F, -1856, -3936));
         r.put(Targets.Kind.HANDLE_HI, Pixels.Ramp.of(0.34F, -997344, -3104768, 0.46F, -3984, -7859, 0.69F, -40, -1856, 1.0F, -1, -1));
         r.put(Targets.Kind.TEXT_FIELD, Pixels.Ramp.flat(0.0F, -16448230, 0.63F, -16718337, 1.0F, -7859));
         r.put(Targets.Kind.TEXT_FIELD_HI, Pixels.Ramp.flat(0.0F, -16448230, 0.63F, -8391425, 1.0F, -1));
         r.put(Targets.Kind.MENU_BG, Pixels.Ramp.flat(0.0F, -16316642, 1.0F, -14803366));
         r.put(Targets.Kind.HOTBAR, Pixels.Ramp.flat(0.0F, -15461312, 0.13F, -16119254, 0.37F, -5234566, 0.5F, -53624, 0.58F, -16718337));
         r.put(Targets.Kind.HOTBAR_SEL, Pixels.Ramp.flat(0.0F, -10860032, 0.37F, -3104768, 0.67F, -7859, 0.88F, -1856, 1.0F, -1));
         r.put(Targets.Kind.XP_BG, Pixels.Ramp.flat(0.0F, -16448230, 0.3F, -15461312, 1.0F, -14013840));
         r.put(Targets.Kind.XP_FILL, Pixels.Ramp.of(0.0F, -16098806, -10855936, 0.45F, -13697203, -7859, 1.0F, -3604528, -48));
         r.put(Targets.Kind.HEART, Pixels.Ramp.flat(0.0F, -14024696, 0.15F, -7733224, 0.3F, -2093014, 0.45F, -53176, 0.7F, -25944, 1.0F, -1));
         r.put(Targets.Kind.HEART_EMPTY, Pixels.Ramp.flat(0.0F, -16448230, 0.2F, -15461312, 1.0F, -7697728));
         r.put(Targets.Kind.FOOD, Pixels.Ramp.flat(0.0F, -14018048, 0.25F, -5218304, 0.45F, -20480, 0.8F, -3936));
         r.put(Targets.Kind.FOOD_EMPTY, Pixels.Ramp.flat(0.0F, -16448230, 0.3F, -15461312, 1.0F, -14013840));
         r.put(Targets.Kind.TOOLTIP_BG, Pixels.Ramp.flat(0.0F, -268106470, 1.0F, -267382732));
         r.put(Targets.Kind.TOOLTIP_FRAME, Pixels.Ramp.of(0.0F, -53624, -16718337, 1.0F, -7859, -53624));
         r.put(Targets.Kind.HILITE, Pixels.Ramp.flat(0.0F, -7859, 1.0F, -3984));
         r.put(Targets.Kind.PROGRESS, Pixels.Ramp.of(0.0F, -16098806, -10855936, 0.5F, -13697203, -7859, 1.0F, -3604528, -48));
      }
   },
   ANTIQUE_MAP("antique_map") {
      @Override
      void fill(Map<Targets.Kind, Pixels.Ramp> r) {
         r.put(
            Targets.Kind.PANEL,
            Pixels.Ramp.of(
               0.0F,
               -13755122,
               -14018036,
               0.22F,
               -9811414,
               -10206170,
               0.33F,
               -5995950,
               -6522294,
               0.55F,
               -5008798,
               -5600678,
               0.78F,
               -1452119,
               -2243439,
               1.0F,
               -463150,
               -858944
            )
         );
         r.put(Targets.Kind.GHOST, Pixels.Ramp.flat(0.0F, -1670755798, 1.0F, -1670755798));
         r.put(
            Targets.Kind.BUTTON,
            Pixels.Ramp.of(
               0.0F, -14806518, -15069176, 0.33F, -11915752, -12441580, 0.44F, -10601440, -11653094, 0.67F, -7707584, -8891340, 1.0F, -1452119, -1452119
            )
         );
         r.put(
            Targets.Kind.BUTTON_HI, Pixels.Ramp.of(0.36F, -11138040, -11924986, 0.46F, -7464430, -9038834, 0.69F, -3653590, -5229534, 1.0F, -466768, -466768)
         );
         r.put(Targets.Kind.BUTTON_OFF, Pixels.Ramp.flat(0.0F, -12965348, 0.17F, -14806004, 0.5F, -13885418));
         r.put(Targets.Kind.SLIDER, Pixels.Ramp.of(0.0F, -14806518, -15069176, 0.17F, -12966892, -13492720, 0.5F, -10601440, -11653094));
         r.put(Targets.Kind.SLIDER_HI, Pixels.Ramp.of(0.0F, -1452119, -1452119, 0.17F, -10601440, -11653094, 1.0F, -1452119, -1452119));
         r.put(Targets.Kind.HANDLE, Pixels.Ramp.of(0.0F, -12966390, -12966390, 0.34F, -7707616, -8759782, 0.44F, -4156358, -5734868, 0.67F, -1125750, -2047888));
         r.put(Targets.Kind.HANDLE_HI, Pixels.Ramp.of(0.34F, -5209042, -6655450, 0.46F, -2577328, -3631558, 0.69F, -728928, -1125750, 1.0F, -2864, -2864));
         r.put(Targets.Kind.TEXT_FIELD, Pixels.Ramp.flat(0.0F, -14806004, 0.63F, -5995950, 1.0F, -1452119));
         r.put(Targets.Kind.TEXT_FIELD_HI, Pixels.Ramp.flat(0.0F, -14806004, 0.63F, -2576272, 1.0F, -463150));
         r.put(Targets.Kind.MENU_BG, Pixels.Ramp.flat(0.0F, -14017520, 1.0F, -9809868));
         r.put(Targets.Kind.HOTBAR, Pixels.Ramp.flat(0.0F, -12966380, 0.13F, -14018034, 0.37F, -8758730, 0.5F, -5995950, 0.58F, -2044772));
         r.put(Targets.Kind.HOTBAR_SEL, Pixels.Ramp.flat(0.0F, -11924986, 0.37F, -7464430, 0.67F, -3653590, 0.88F, -1523600, 1.0F, -3896));
         r.put(Targets.Kind.XP_BG, Pixels.Ramp.flat(0.0F, -14806004, 0.3F, -12966380, 1.0F, -9810384));
         r.put(Targets.Kind.XP_FILL, Pixels.Ramp.of(0.0F, -10864120, -10864120, 0.45F, -3631574, -2578376, 1.0F, -3920, -2872));
         r.put(Targets.Kind.HEART, Pixels.Ramp.flat(0.0F, -14022650, 0.15F, -10875382, 0.3F, -6677998, 0.45F, -3657686, 0.7F, -1539990, 1.0F, -7984));
         r.put(Targets.Kind.HEART_EMPTY, Pixels.Ramp.flat(0.0F, -14806004, 0.2F, -12966380, 1.0F, -2572150));
         r.put(Targets.Kind.FOOD, Pixels.Ramp.flat(0.0F, -14019574, 0.25F, -8762850, 0.45F, -4685766, 0.8F, -993120));
         r.put(Targets.Kind.FOOD_EMPTY, Pixels.Ramp.flat(0.0F, -14806004, 0.3F, -12966380, 1.0F, -9810384));
         r.put(Targets.Kind.TOOLTIP_BG, Pixels.Ramp.flat(0.0F, -232121842, 1.0F, -231070188));
         r.put(Targets.Kind.TOOLTIP_FRAME, Pixels.Ramp.of(0.0F, -3631574, -7710182, 1.0F, -993120, -3631574));
         r.put(Targets.Kind.HILITE, Pixels.Ramp.flat(0.0F, -2056128, 1.0F, -999328));
         r.put(Targets.Kind.PROGRESS, Pixels.Ramp.of(0.0F, -11922934, -11922934, 0.5F, -6937062, -5228002, 1.0F, -2596806, -1537464));
      }
   },
   HORROR("horror") {
      @Override
      void fill(Map<Targets.Kind, Pixels.Ramp> r) {
         r.put(
            Targets.Kind.PANEL,
            Pixels.Ramp.of(
               0.0F,
               -16513788,
               -16513788,
               0.22F,
               -16118774,
               -16250616,
               0.33F,
               -15065830,
               -15460844,
               0.55F,
               -15855602,
               -16053237,
               0.78F,
               -14276058,
               -14934244,
               1.0F,
               -10591141,
               -11907000
            )
         );
         r.put(Targets.Kind.GHOST, Pixels.Ramp.flat(0.0F, -1268882341, 1.0F, -1268882341));
         r.put(
            Targets.Kind.BUTTON,
            Pixels.Ramp.of(
               0.0F, -9538453, -10854312, 0.33F, -15592430, -15855602, 0.44F, -14802658, -15197672, 0.67F, -12959943, -13618129, 1.0F, -2695985, -2695985
            )
         );
         r.put(
            Targets.Kind.BUTTON_HI, Pixels.Ramp.of(0.36F, -13760505, -14285306, 0.46F, -11661299, -12448501, 0.69F, -7985889, -9298407, 1.0F, -989476, -989476)
         );
         r.put(Targets.Kind.BUTTON_OFF, Pixels.Ramp.flat(0.0F, -14013143, 0.17F, -16119030, 0.5F, -15526637));
         r.put(Targets.Kind.SLIDER, Pixels.Ramp.of(0.0F, -9538453, -10854312, 0.17F, -15855602, -16118774, 0.5F, -14802658, -15197672));
         r.put(Targets.Kind.SLIDER_HI, Pixels.Ramp.of(0.0F, -2695985, -2695985, 0.17F, -14802658, -15197672, 1.0F, -2695985, -2695985));
         r.put(
            Targets.Kind.HANDLE, Pixels.Ramp.of(0.0F, -15066086, -15066086, 0.34F, -10854312, -11644084, 0.44F, -7433079, -8748938, 0.67F, -3617088, -4932947)
         );
         r.put(Targets.Kind.HANDLE_HI, Pixels.Ramp.of(0.34F, -8748938, -9801626, 0.46F, -5722462, -7433079, 0.69F, -2301228, -3617088, 1.0F, -722706, -722706));
         r.put(Targets.Kind.TEXT_FIELD, Pixels.Ramp.flat(0.0F, -16447995, 0.63F, -9538453, 1.0F, -2695985));
         r.put(Targets.Kind.TEXT_FIELD_HI, Pixels.Ramp.flat(0.0F, -16447995, 0.63F, -5722462, 1.0F, -722706));
         r.put(Targets.Kind.MENU_BG, Pixels.Ramp.flat(0.0F, -16250616, 1.0F, -14276058));
         r.put(Targets.Kind.HOTBAR, Pixels.Ramp.flat(0.0F, -15065830, 0.13F, -16053237, 0.37F, -12959943, 0.5F, -10591141, 0.58F, -6643563));
         r.put(Targets.Kind.HOTBAR_SEL, Pixels.Ramp.flat(0.0F, -13760505, 0.37F, -8775147, 0.67F, -3657686, 0.88F, -1534838, 1.0F, -464670));
         r.put(Targets.Kind.XP_BG, Pixels.Ramp.flat(0.0F, -16447995, 0.3F, -15065830, 1.0F, -12959943));
         r.put(Targets.Kind.XP_FILL, Pixels.Ramp.of(0.0F, -14796260, -14796260, 0.45F, -10577322, -9524636, 1.0F, -3608386, -2557744));
         r.put(Targets.Kind.HEART, Pixels.Ramp.flat(0.0F, -15596540, 0.15F, -12711416, 0.3F, -8776688, 0.45F, -6019552, 0.7F, -3114384, 1.0F, -729382));
         r.put(Targets.Kind.HEART_EMPTY, Pixels.Ramp.flat(0.0F, -16447995, 0.2F, -15065830, 1.0F, -5722462));
         r.put(Targets.Kind.FOOD, Pixels.Ramp.flat(0.0F, -15593976, 0.25F, -11648462, 0.45F, -7438236, 0.8F, -2304832));
         r.put(Targets.Kind.FOOD_EMPTY, Pixels.Ramp.flat(0.0F, -16447995, 0.3F, -15065830, 1.0F, -12959943));
         r.put(Targets.Kind.TOOLTIP_BG, Pixels.Ramp.flat(0.0F, -234420217, 1.0F, -233630445));
         r.put(Targets.Kind.TOOLTIP_FRAME, Pixels.Ramp.of(0.0F, -7433079, -8775147, 1.0F, -2695985, -7433079));
         r.put(Targets.Kind.HILITE, Pixels.Ramp.flat(0.0F, -4932947, 1.0F, -2695985));
         r.put(Targets.Kind.PROGRESS, Pixels.Ramp.of(0.0F, -9824750, -9824750, 0.5F, -2078658, -1552312, 1.0F, -745328, -477016));
      }
   },
   APOCALYPSE("apocalypse") {
      @Override
      void fill(Map<Targets.Kind, Pixels.Ramp> r) {
         r.put(
            Targets.Kind.PANEL,
            Pixels.Ramp.of(
               0.0F,
               -15988216,
               -15988216,
               0.22F,
               -15396337,
               -15593716,
               0.33F,
               -14278372,
               -14672873,
               0.55F,
               -15067372,
               -15330544,
               0.78F,
               -12765135,
               -13423064,
               1.0F,
               -8753052,
               -9937068
            )
         );
         r.put(Targets.Kind.GHOST, Pixels.Ramp.flat(0.0F, -1267044252, 1.0F, -1267044252));
         r.put(
            Targets.Kind.BUTTON,
            Pixels.Ramp.of(
               0.0F, -14806006, -15068664, 0.33F, -12702694, -13096938, 0.44F, -10862552, -11651038, 0.67F, -7969730, -9021386, 1.0F, -1646641, -1646641
            )
         );
         r.put(Targets.Kind.BUTTON_HI, Pixels.Ramp.of(0.36F, -12052476, -12708860, 0.46F, -8770550, -9820664, 0.69F, -4698086, -6142956, 1.0F, -5944, -5944));
         r.put(Targets.Kind.BUTTON_OFF, Pixels.Ramp.flat(0.0F, -14014942, 0.17F, -15725044, 0.5F, -15067372));
         r.put(Targets.Kind.SLIDER, Pixels.Ramp.of(0.0F, -14806006, -15068664, 0.17F, -12702694, -13096938, 0.5F, -10862552, -11651038));
         r.put(Targets.Kind.SLIDER_HI, Pixels.Ramp.of(0.0F, -1646641, -1646641, 0.17F, -10862552, -11651038, 1.0F, -1646641, -1646641));
         r.put(
            Targets.Kind.HANDLE, Pixels.Ramp.of(0.0F, -14803942, -14803942, 0.34F, -10593708, -11383224, 0.44F, -7436160, -8752020, 0.67F, -3620170, -4936030)
         );
         r.put(Targets.Kind.HANDLE_HI, Pixels.Ramp.of(0.34F, -7714274, -8765928, 0.46F, -3642840, -4957152, 0.69F, -1007536, -2060224, 1.0F, -3880, -3880));
         r.put(Targets.Kind.TEXT_FIELD, Pixels.Ramp.flat(0.0F, -16251130, 0.63F, -9542054, 1.0F, -1646641));
         r.put(Targets.Kind.TEXT_FIELD_HI, Pixels.Ramp.flat(0.0F, -16251130, 0.63F, -3639254, 1.0F, -3880));
         r.put(Targets.Kind.MENU_BG, Pixels.Ramp.flat(0.0F, -15856630, 1.0F, -13751772));
         r.put(Targets.Kind.HOTBAR, Pixels.Ramp.flat(0.0F, -14409701, 0.13F, -15856630, 0.37F, -12765135, 0.5F, -10594740, 0.58F, -6647676));
         r.put(Targets.Kind.HOTBAR_SEL, Pixels.Ramp.flat(0.0F, -12971004, 0.37F, -7718384, 0.67F, -2065888, 0.88F, -741280, 1.0F, -3880));
         r.put(Targets.Kind.XP_BG, Pixels.Ramp.flat(0.0F, -16251130, 0.3F, -15067372, 1.0F, -12765135));
         r.put(Targets.Kind.XP_FILL, Pixels.Ramp.of(0.0F, -14011376, -14011376, 0.45F, -7693778, -6641098, 1.0F, -2036568, -1248064));
         r.put(Targets.Kind.HEART, Pixels.Ramp.flat(0.0F, -15203326, 0.15F, -11924474, 0.3F, -7726578, 0.45F, -4706276, 0.7F, -2064278, 1.0F, -466728));
         r.put(Targets.Kind.HEART_EMPTY, Pixels.Ramp.flat(0.0F, -16251130, 0.2F, -15067372, 1.0F, -5726060));
         r.put(Targets.Kind.FOOD, Pixels.Ramp.flat(0.0F, -15201276, 0.25F, -9815532, 0.45F, -5215704, 0.8F, -997232));
         r.put(Targets.Kind.FOOD_EMPTY, Pixels.Ramp.flat(0.0F, -16251130, 0.3F, -15067372, 1.0F, -12765135));
         r.put(Targets.Kind.TOOLTIP_BG, Pixels.Ramp.flat(0.0F, -233960438, 1.0F, -233171180));
         r.put(Targets.Kind.TOOLTIP_FRAME, Pixels.Ramp.of(0.0F, -3639254, -7718384, 1.0F, -7436160, -3639254));
         r.put(Targets.Kind.HILITE, Pixels.Ramp.flat(0.0F, -1531840, 1.0F, -737168));
         r.put(Targets.Kind.PROGRESS, Pixels.Ramp.of(0.0F, -9821176, -9821176, 0.5F, -2065888, -1537488, 1.0F, -14192, -10072));
      }
   },
   FALL("fall") {
      @Override
      void fill(Map<Targets.Kind, Pixels.Ramp> r) {
         r.put(
            Targets.Kind.PANEL,
            Pixels.Ramp.of(
               0.0F,
               -15069690,
               -15201275,
               0.22F,
               -13887476,
               -14281718,
               0.33F,
               -11916778,
               -12573678,
               0.55F,
               -13755890,
               -14150132,
               0.78F,
               -10865632,
               -11785190,
               1.0F,
               -2583480,
               -4161992
            )
         );
         r.put(Targets.Kind.GHOST, Pixels.Ramp.flat(0.0F, -1264031180, 1.0F, -1264031180));
         r.put(
            Targets.Kind.BUTTON,
            Pixels.Ramp.of(
               0.0F, -14019576, -14413306, 0.33F, -11654638, -12180464, 0.44F, -9815524, -10735080, 0.67F, -6661590, -7844316, 1.0F, -599904, -599904
            )
         );
         r.put(Targets.Kind.BUTTON_HI, Pixels.Ramp.of(0.36F, -11923948, -12579822, 0.46F, -8775134, -9824738, 0.69F, -4702150, -6277582, 1.0F, -5944, -5944));
         r.put(Targets.Kind.BUTTON_OFF, Pixels.Ramp.flat(0.0F, -12965346, 0.17F, -15068660, 0.5F, -14017004));
         r.put(Targets.Kind.SLIDER, Pixels.Ramp.of(0.0F, -14019576, -14413306, 0.17F, -12705264, -13230578, 0.5F, -9815524, -10735080));
         r.put(Targets.Kind.SLIDER_HI, Pixels.Ramp.of(0.0F, -599904, -599904, 0.17F, -9815524, -10735080, 1.0F, -599904, -599904));
         r.put(Targets.Kind.HANDLE, Pixels.Ramp.of(0.0F, -11916794, -11916794, 0.34F, -5741542, -7055850, 0.44F, -2188752, -3636188, 0.67F, -9072, -603016));
         r.put(Targets.Kind.HANDLE_HI, Pixels.Ramp.of(0.34F, -3636188, -5213666, 0.46F, -1003448, -2188752, 0.69F, -5968, -9072, 1.0F, -2340, -2340));
         r.put(Targets.Kind.TEXT_FIELD, Pixels.Ramp.flat(0.0F, -15069690, 0.63F, -5741542, 1.0F, -599904));
         r.put(Targets.Kind.TEXT_FIELD_HI, Pixels.Ramp.flat(0.0F, -15069690, 0.63F, -2188752, 1.0F, -3888));
         r.put(Targets.Kind.MENU_BG, Pixels.Ramp.flat(0.0F, -14019064, 1.0F, -9815524));
         r.put(Targets.Kind.HOTBAR, Pixels.Ramp.flat(0.0F, -12967920, 0.13F, -14281718, 0.37F, -10865632, 0.5F, -8762840, 0.58F, -4158896));
         r.put(Targets.Kind.HOTBAR_SEL, Pixels.Ramp.flat(0.0F, -11916794, 0.37F, -5741542, 0.67F, -1531856, 0.88F, -11654, 1.0F, -2856));
         r.put(Targets.Kind.XP_BG, Pixels.Ramp.flat(0.0F, -15069690, 0.3F, -12967920, 1.0F, -9815524));
         r.put(Targets.Kind.XP_FILL, Pixels.Ramp.of(0.0F, -10864120, -10864120, 0.45F, -2578384, -1788868, 1.0F, -3920, -2872));
         r.put(Targets.Kind.HEART, Pixels.Ramp.flat(0.0F, -14023164, 0.15F, -10613238, 0.3F, -6283756, 0.45F, -3131350, 0.7F, -1013142, 1.0F, -6440));
         r.put(Targets.Kind.HEART_EMPTY, Pixels.Ramp.flat(0.0F, -15069690, 0.2F, -12967920, 1.0F, -3628936));
         r.put(Targets.Kind.FOOD, Pixels.Ramp.flat(0.0F, -14020604, 0.25F, -7717362, 0.45F, -2590690, 0.8F, -10080));
         r.put(Targets.Kind.FOOD_EMPTY, Pixels.Ramp.flat(0.0F, -15069690, 0.3F, -12967920, 1.0F, -9815524));
         r.put(Targets.Kind.TOOLTIP_BG, Pixels.Ramp.flat(0.0F, -232910840, 1.0F, -231859698));
         r.put(Targets.Kind.TOOLTIP_FRAME, Pixels.Ramp.of(0.0F, -1534422, -7724000, 1.0F, -599904, -1534422));
         r.put(Targets.Kind.HILITE, Pixels.Ramp.flat(0.0F, -1003440, 1.0F, -11654));
         r.put(Targets.Kind.PROGRESS, Pixels.Ramp.of(0.0F, -9819640, -9819640, 0.5F, -1535958, -1007560, 1.0F, -10096, -6992));
      }
   };

   public final String key;
   private final Map<Targets.Kind, Pixels.Ramp> ramps = new EnumMap<>(Targets.Kind.class);
   private final Map<Targets.Kind, Pixels.Ramp> moved = new ConcurrentHashMap<>();
   private volatile int movedVersion = -1;
   static final Set<String> RELEASED = Set.of("halloween", "hologram", "winter", "space", "arcade", "horror", "antique_map", "apocalypse", "fall");
   static volatile boolean showUnreleased = Boolean.getBoolean("immersivescreens.unreleased");

   Theme(String key) {
      this.key = key;
      this.fill(this.ramps);
   }

   abstract void fill(Map<Targets.Kind, Pixels.Ramp> var1);

   public Pixels.Ramp ramp(Targets.Kind kind) {
      Pixels.Ramp own = this.ramps.get(kind);
      if (own != null && Palette.any(this)) {
         int v = Palette.version();
         if (v != this.movedVersion) {
            this.moved.clear();
            this.movedVersion = v;
         }

         return this.moved.computeIfAbsent(kind, k -> own.map(this::tone));
      } else {
         return own;
      }
   }

   public int tone(int colour) {
      return Palette.apply(this, colour);
   }

   public boolean halloween() {
      return this == HALLOWEEN;
   }

   public boolean lightPanel() {
      return this == ANTIQUE_MAP;
   }

   public String translationKey() {
      return "immersivescreens.theme." + this.key;
   }

   public boolean released() {
      return showUnreleased || RELEASED.contains(this.key);
   }

   public static Theme[] available() {
      return Arrays.stream(values()).filter(Theme::released).toArray(Theme[]::new);
   }

   public static Theme seasonal(int month, Theme own) {
      Theme base = own != null ? own : HOLOGRAM;

      Theme season = switch (month) {
         case 10 -> HALLOWEEN;
         case 11 -> FALL;
         case 12 -> WINTER;
         default -> null;
      };
      return season != null && season.released() ? season : base;
   }

   public static Theme byKey(String key) {
      for (Theme t : values()) {
         if (t.key.equalsIgnoreCase(key)) {
            return t;
         }
      }

      return null;
   }

   private int pick(int halloween, int hologram, int winter, int space, int arcade, int antique, int horror, int apocalypse, int fall) {
      return this.tone(switch (this) {
         case HALLOWEEN -> halloween;
         case HOLOGRAM -> hologram;
         case WINTER -> winter;
         case SPACE -> space;
         case ARCADE -> arcade;
         case ANTIQUE_MAP -> antique;
         case HORROR -> horror;
         case APOCALYPSE -> apocalypse;
         case FALL -> fall;
      });
   }

   private int[] tones(int[] colours) {
      if (Palette.any(this)) {
         for (int i = 0; i < colours.length; i++) {
            colours[i] = colours[i] == 0 ? 0 : this.tone(colours[i]);
         }
      }

      return colours;
   }

   public int frame() {
      return this.pick(-30177, -11542273, -2100225, -7701249, -53624, -10864098, -4932947, -7437192, -3639254);
   }

   public int frameBright() {
      return this.pick(-11654, -1507329, -1, -1186049, -7859, -3631574, -1511712, -1531840, -604064);
   }

   public int glow() {
      return this.pick(16742420, 3986175, 9227263, 9067775, 16723592, 14725216, 658442, 1313798, 15239210);
   }

   public int label() {
      int text = Palette.text(this);
      return text >= 0 ? 0xFF000000 | text : this.pick(-20398, -7343873, -1378561, -2305281, -7859, -12966894, -2695985, -1646641, -597312);
   }

   public int buttonText(boolean hovered) {
      if (hovered) {
         return this.pick(16774368, 16777215, 16777215, 16777215, 16777215, 16774368, 16051428, 16774372, 16774368);
      }

      int text = Palette.text(this);
      return text >= 0 ? text : this.pick(16756818, 12580607, 15398655, 14471935, 16769357, 15918272, 13160128, 15130575, 16179904);
   }

   public int[] shards() {
      return this.tones(switch (this) {
         case HALLOWEEN -> new int[]{-30177, -6669616, -20416, -14020042};
         case HOLOGRAM -> new int[]{-11542273, -7343873, -14702368, -1507329};
         case WINTER -> new int[]{-1, -3151105, -1556406, -13715366};
         case SPACE -> new int[]{-5730049, -12596993, -1027920, -1186049};
         case ARCADE -> new int[]{-53624, -16718337, -7859, -13697203};
         case ANTIQUE_MAP -> new int[]{-1452119, -2243439, -10864098, -4706262};
         case HORROR -> new int[]{-14276058, -10591141, -2695985, -3657686};
         case APOCALYPSE -> new int[]{-12765135, -8753052, -7714274, -2065888};
         case FALL -> new int[]{-3655140, -1534422, -1130432, -7724000};
      });
   }

   public int panelColour() {
      return this.pick(-12969400, -15975328, -14726539, -14542254, -15329718, -1913444, -14276058, -12765135, -10865632);
   }

   public int[] fire() {
      return this.tones(switch (this) {
         case HALLOWEEN -> new int[]{0, -14022086, -10873744, -7722336, -3649510, -34288, -20416, -3936};
         case HOLOGRAM -> new int[]{0, -16374721, -16102790, -15764304, -14702368, -11545345, -6295297, -1};
         case WINTER -> new int[]{0, -12974072, -8777712, -4186088, -1549808, -26080, -12208, -1840};
         case SPACE -> new int[]{0, -15463878, -14019472, -10870608, -6672160, -2076432, -24328, -1};
         case ARCADE -> new int[]{0, -9830400, -9830400, -2097152, -2097152, -32768, -7859, -1};
         case ANTIQUE_MAP -> new int[]{0, -14019576, -10868210, -7455214, -3644392, -1533392, -470928, -2864};
         case HORROR -> new int[]{0, -15071740, -12973050, -10086392, -7066610, -4437480, -2591696, -1531808};
         case APOCALYPSE -> new int[]{0, -14808574, -11921916, -8771064, -5224432, -2065888, -741296, -5968};
         case FALL -> new int[]{0, -14021116, -10871288, -7457776, -3646952, -1537496, -475056, -3904};
      });
   }

   public boolean chunky() {
      return this == ARCADE;
   }

   public int mote() {
      return this.pick(16751152, 9433343, 16777215, 13154559, 16769357, 15784104, 13160128, 12103840, 15777904);
   }

   public int backdropTop() {
      return this.pick(1343489054, 1342179862, 1342575656, 1510212122, 1510081038, 1343491076, 1644299010, 1510606854, 1344803334);
   }

   public int backdropBottom() {
      return this.pick(1881673786, 1879251504, 1880242784, 2048133690, 2047741488, 2016025098, -1946157056, -2146169336, 2017073672);
   }

   public int menuTintTop() {
      return this.pick(1611400210, 1610680336, 1610879008, 1745093146, 1744962062, 1880361990, 2013595141, 1879705606, 1613763592);
   }

   public int menuTintBottom() {
      return this.pick(1884232517, 1879780426, 1880242784, 2015368272, 2014581824, -2009455598, -1811807486, -1977740278, -2141969392);
   }

   public int loadingBackground() {
      return this.pick(-15267297, -16643562, -15981504, -16317156, -16316642, -14411764, -16316409, -15856630, -14019064);
   }

   public int loadingTrack() {
      return this.pick(-14020042, -16374721, -15585201, -15068096, -15461312, -11914208, -15065830, -14409701, -11916778);
   }

   public int loadingFrom() {
      return this.pick(10107600, 2074848, 15220810, 4180223, 3080013, 9067034, 6186075, 9058832, 12075038);
   }

   public int loadingTo() {
      return this.pick(16747039, 15269887, 16777215, 13652223, 16769357, 15784096, 14081231, 15245376, 15777856);
   }

   public int logo() {
      return this.pick(16756816, 9433343, 14217471, 13154559, 16769357, 15256728, 12107440, 14208180, 16044192);
   }

   public boolean art() {
      return this == WINTER || this == SPACE || this == ARCADE || this == ANTIQUE_MAP || this == HORROR || this == APOCALYPSE || this == FALL;
   }

   public boolean opensInPlace() {
      return this == ANTIQUE_MAP || this == HORROR || this == APOCALYPSE;
   }
}
