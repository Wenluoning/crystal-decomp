package com.jackgarden.crystalcage.modules;

import com.jackgarden.crystalcage.CrystalCageAddon;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent.Pre;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.KeybindSetting.Builder;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.meteorclient.utils.world.BlockUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.class_1268;
import net.minecraft.class_1511;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3965;

public class CrystalCage extends Module {
   private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
   private final SettingGroup sgStructure = this.settings.createGroup("Structure");
   private final SettingGroup sgAdvanced = this.settings.createGroup("Advanced");
   private final SettingGroup sgRender = this.settings.createGroup("Render");
   private final Setting<Keybind> buildKey = this.sgGeneral
      .add(
         ((Builder)((Builder)((Builder)new Builder().name("build-key")).description("Press to build the obsidian cage and place end crystals around it."))
               .defaultValue(Keybind.fromKey(71)))
            .action(this::build)
            .build()
      );
   private final Setting<Keybind> clearKey = this.sgGeneral
      .add(
         ((Builder)((Builder)((Builder)new Builder().name("clear-key")).description("Press to break the crystals and obsidian from the last build."))
               .defaultValue(Keybind.fromKey(88)))
            .action(this::clear)
            .build()
      );
   private final Setting<Boolean> autoClear = this.sgGeneral
      .add(
         ((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)new meteordevelopment.meteorclient.settings.BoolSetting.Builder()
                     .name("auto-clear"))
                  .description("Clear the previous structure before building a new one."))
               .defaultValue(true))
            .build()
      );
   private final Setting<Boolean> onlyInAir = this.sgGeneral
      .add(
         ((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)new meteordevelopment.meteorclient.settings.BoolSetting.Builder()
                     .name("only-in-air"))
                  .description("Only trigger when you are not standing on the ground."))
               .defaultValue(false))
            .build()
      );
   private final Setting<Integer> radius = this.sgStructure
      .add(
         ((meteordevelopment.meteorclient.settings.IntSetting.Builder)((meteordevelopment.meteorclient.settings.IntSetting.Builder)((meteordevelopment.meteorclient.settings.IntSetting.Builder)new meteordevelopment.meteorclient.settings.IntSetting.Builder()
                     .name("radius"))
                  .description("Radius of the obsidian cage (1 = 3x3, 2 = 5x5)."))
               .defaultValue(1))
            .range(1, 3)
            .sliderRange(1, 3)
            .build()
      );
   private final Setting<Integer> height = this.sgStructure
      .add(
         ((meteordevelopment.meteorclient.settings.IntSetting.Builder)((meteordevelopment.meteorclient.settings.IntSetting.Builder)((meteordevelopment.meteorclient.settings.IntSetting.Builder)new meteordevelopment.meteorclient.settings.IntSetting.Builder()
                     .name("height"))
                  .description("Wall height above your feet."))
               .defaultValue(2))
            .range(1, 5)
            .sliderRange(1, 5)
            .build()
      );
   private final Setting<Boolean> floor = this.sgStructure
      .add(
         ((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)new meteordevelopment.meteorclient.settings.BoolSetting.Builder()
                     .name("floor"))
                  .description("Place an obsidian floor beneath you so you do not fall."))
               .defaultValue(true))
            .build()
      );
   private final Setting<Boolean> roof = this.sgStructure
      .add(
         ((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)new meteordevelopment.meteorclient.settings.BoolSetting.Builder()
                     .name("roof"))
                  .description("Close the top of the cage."))
               .defaultValue(false))
            .build()
      );
   private final Setting<CrystalCage.CrystalLayout> crystalLayout = this.sgStructure
      .add(
         ((meteordevelopment.meteorclient.settings.EnumSetting.Builder)((meteordevelopment.meteorclient.settings.EnumSetting.Builder)((meteordevelopment.meteorclient.settings.EnumSetting.Builder)new meteordevelopment.meteorclient.settings.EnumSetting.Builder()
                     .name("crystal-layout"))
                  .description("Where to place end crystals on the surrounding obsidian."))
               .defaultValue(CrystalCage.CrystalLayout.Corners4))
            .build()
      );
   private final Setting<Integer> crystals = this.sgStructure
      .add(
         ((meteordevelopment.meteorclient.settings.IntSetting.Builder)((meteordevelopment.meteorclient.settings.IntSetting.Builder)((meteordevelopment.meteorclient.settings.IntSetting.Builder)new meteordevelopment.meteorclient.settings.IntSetting.Builder()
                     .name("max-crystals"))
                  .description("Maximum number of end crystals to place in one build."))
               .defaultValue(4))
            .range(1, 16)
            .sliderRange(1, 16)
            .build()
      );
   private final Setting<Integer> perTick = this.sgAdvanced
      .add(
         ((meteordevelopment.meteorclient.settings.IntSetting.Builder)((meteordevelopment.meteorclient.settings.IntSetting.Builder)((meteordevelopment.meteorclient.settings.IntSetting.Builder)new meteordevelopment.meteorclient.settings.IntSetting.Builder()
                     .name("blocks-per-tick"))
                  .description("How many blocks/crystals to place each tick. Higher is faster."))
               .defaultValue(4))
            .range(1, 36)
            .sliderRange(1, 36)
            .build()
      );
   private final Setting<Boolean> rotate = this.sgAdvanced
      .add(
         ((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)new meteordevelopment.meteorclient.settings.BoolSetting.Builder()
                     .name("rotate"))
                  .description("Rotate your camera toward each placement (off = silent fast placement)."))
               .defaultValue(false))
            .build()
      );
   private final Setting<Boolean> swingHand = this.sgAdvanced
      .add(
         ((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)new meteordevelopment.meteorclient.settings.BoolSetting.Builder()
                     .name("swing-hand"))
                  .description("Swing your hand visually when placing."))
               .defaultValue(true))
            .build()
      );
   private final Setting<Boolean> showPreview = this.sgRender
      .add(
         ((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)((meteordevelopment.meteorclient.settings.BoolSetting.Builder)new meteordevelopment.meteorclient.settings.BoolSetting.Builder()
                     .name("show-preview"))
                  .description("Highlight the cage and crystal positions before building."))
               .defaultValue(true))
            .build()
      );
   private final Setting<SettingColor> cageColor = this.sgRender
      .add(
         ((meteordevelopment.meteorclient.settings.ColorSetting.Builder)((meteordevelopment.meteorclient.settings.ColorSetting.Builder)new meteordevelopment.meteorclient.settings.ColorSetting.Builder()
                  .name("cage-color"))
               .description("Preview color for obsidian."))
            .defaultValue(new SettingColor(120, 60, 220, 90))
            .build()
      );
   private final List<CrystalCage.Task> queue = new ArrayList<>();
   private final List<class_2338> placedObsidian = new ArrayList<>();
   private final List<class_2338> crystalBases = new ArrayList<>();
   private final List<class_2338> preview = new ArrayList<>();

   public CrystalCage() {
      super(CrystalCageAddon.CATEGORY, "crystal-cage", "One-click airborne obsidian cage with end crystals placed around it.");
   }

   public void onDeactivate() {
      this.queue.clear();
      this.placedObsidian.clear();
      this.crystalBases.clear();
      this.preview.clear();
   }

   private void build() {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         if ((Boolean)this.onlyInAir.get() && this.mc.field_1724.method_24828()) {
            this.warning("You must be in the air to build.", new Object[0]);
         } else {
            int r = (Integer)this.radius.get();
            int h = (Integer)this.height.get();
            class_2338 c = this.mc.field_1724.method_24515();
            int baseY = c.method_10264() - 1;
            Set<class_2338> obsidianPositions = new LinkedHashSet<>();
            Set<class_2338> crystalPositions = new LinkedHashSet<>();
            if ((Boolean)this.floor.get()) {
               for (int dx = -r; dx <= r; dx++) {
                  for (int dz = -r; dz <= r; dz++) {
                     obsidianPositions.add(new class_2338(c.method_10263() + dx, baseY, c.method_10260() + dz));
                  }
               }
            }

            for (int y = c.method_10264(); y < c.method_10264() + h; y++) {
               for (int dx = -r; dx <= r; dx++) {
                  for (int dz = -r; dz <= r; dz++) {
                     if (Math.abs(dx) == r || Math.abs(dz) == r) {
                        obsidianPositions.add(new class_2338(c.method_10263() + dx, y, c.method_10260() + dz));
                     }
                  }
               }
            }

            if ((Boolean)this.roof.get()) {
               int roofY = c.method_10264() + h;

               for (int dx = -r; dx <= r; dx++) {
                  for (int dzx = -r; dzx <= r; dzx++) {
                     obsidianPositions.add(new class_2338(c.method_10263() + dx, roofY, c.method_10260() + dzx));
                  }
               }
            }

            CrystalCage.CrystalLayout layout = (CrystalCage.CrystalLayout)this.crystalLayout.get();
            if (layout != CrystalCage.CrystalLayout.None) {
               int crystalBaseY = this.floor.get() ? baseY : c.method_10264();
               List<class_2338> bases = new ArrayList<>();
               if (layout == CrystalCage.CrystalLayout.Corners4) {
                  bases.add(new class_2338(c.method_10263() + r + 1, crystalBaseY, c.method_10260()));
                  bases.add(new class_2338(c.method_10263() - r - 1, crystalBaseY, c.method_10260()));
                  bases.add(new class_2338(c.method_10263(), crystalBaseY, c.method_10260() + r + 1));
                  bases.add(new class_2338(c.method_10263(), crystalBaseY, c.method_10260() - r - 1));
               } else if (layout != CrystalCage.CrystalLayout.Ring8) {
                  if (layout == CrystalCage.CrystalLayout.Top4) {
                     int topY = c.method_10264() + h;
                     bases.add(new class_2338(c.method_10263() + r, topY, c.method_10260()));
                     bases.add(new class_2338(c.method_10263() - r, topY, c.method_10260()));
                     bases.add(new class_2338(c.method_10263(), topY, c.method_10260() + r));
                     bases.add(new class_2338(c.method_10263(), topY, c.method_10260() - r));
                     obsidianPositions.add(new class_2338(c.method_10263() + r, topY - 1, c.method_10260()));
                     obsidianPositions.add(new class_2338(c.method_10263() - r, topY - 1, c.method_10260()));
                     obsidianPositions.add(new class_2338(c.method_10263(), topY - 1, c.method_10260() + r));
                     obsidianPositions.add(new class_2338(c.method_10263(), topY - 1, c.method_10260() - r));
                  }
               } else {
                  int outer = r + 1;

                  for (int dx = -outer; dx <= outer; dx++) {
                     for (int dzx = -outer; dzx <= outer; dzx++) {
                        if (Math.abs(dx) == outer || Math.abs(dzx) == outer) {
                           bases.add(new class_2338(c.method_10263() + dx, crystalBaseY, c.method_10260() + dzx));
                        }
                     }
                  }
               }

               int max = (Integer)this.crystals.get();

               for (class_2338 base : bases) {
                  if (crystalPositions.size() >= max) {
                     break;
                  }

                  obsidianPositions.add(base);
                  crystalPositions.add(base.method_10084());
               }
            }

            obsidianPositions.removeIf(posx -> !this.mc.field_1687.method_8320(posx).method_45474());
            crystalPositions.removeIf(posx -> !this.mc.field_1687.method_8320(posx).method_45474());
            int needObsidian = obsidianPositions.size();
            int needCrystals = crystalPositions.size();
            FindItemResult obs = InvUtils.find(new class_1792[]{class_1802.field_8281});
            FindItemResult cry = InvUtils.find(new class_1792[]{class_1802.field_8301});
            if (obs.count() < needObsidian) {
               this.error("Not enough obsidian: need %d, have %d.", new Object[]{needObsidian, obs.count()});
            } else if (cry.count() < needCrystals) {
               this.error("Not enough end crystals: need %d, have %d.", new Object[]{needCrystals, cry.count()});
            } else {
               if ((Boolean)this.autoClear.get() && (!this.placedObsidian.isEmpty() || !this.crystalBases.isEmpty())) {
                  this.clear();
               }

               this.queue.clear();
               this.placedObsidian.clear();
               this.crystalBases.clear();
               this.preview.clear();
               List<class_2338> sortedObsidian = new ArrayList<>();
               Set<class_2338> remaining = new HashSet<>(obsidianPositions);
               Set<class_2338> placed = new HashSet<>();

               while (!remaining.isEmpty()) {
                  class_2338 best = null;
                  double bestScore = Double.MAX_VALUE;

                  for (class_2338 pos : remaining) {
                     if (this.hasSolidNeighbor(pos, placed)) {
                        double score = (double)(Math.abs(pos.method_10263() - c.method_10263()) + Math.abs(pos.method_10260() - c.method_10260()))
                           + (double)(pos.method_10264() - baseY) * 0.1;
                        if (score < bestScore) {
                           bestScore = score;
                           best = pos;
                        }
                     }
                  }

                  if (best == null) {
                     sortedObsidian.addAll(remaining);
                     break;
                  }

                  sortedObsidian.add(best);
                  placed.add(best);
                  remaining.remove(best);
               }

               for (class_2338 posx : sortedObsidian) {
                  this.queue.add(new CrystalCage.Task(posx, false, 0));
               }

               for (class_2338 posx : crystalPositions) {
                  this.queue.add(new CrystalCage.Task(posx, true, 0));
               }

               this.crystalBases.addAll(crystalPositions);
               this.preview.addAll(sortedObsidian);
               this.preview.addAll(crystalPositions);
               this.info("Building cage: %d obsidian, %d crystals.", new Object[]{needObsidian, needCrystals});
            }
         }
      }
   }

   private boolean hasSolidNeighbor(class_2338 pos, Set<class_2338> placed) {
      for (class_2350 d : class_2350.values()) {
         class_2338 n = pos.method_10093(d);
         if (placed.contains(n)) {
            return true;
         }

         if (!this.mc.field_1687.method_8320(n).method_45474()) {
            return true;
         }
      }

      return false;
   }

   @EventHandler
   private void onTick(Pre event) {
      if (!this.queue.isEmpty()) {
         if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
            int limit = Math.min((Integer)this.perTick.get(), this.queue.size());
            List<CrystalCage.Task> retry = new ArrayList<>();

            for (int i = 0; i < limit; i++) {
               CrystalCage.Task task = this.queue.remove(0);
               boolean ok;
               if (task.crystal()) {
                  ok = this.placeCrystal(task.pos());
               } else {
                  ok = this.placeObsidian(task.pos());
               }

               if (!ok && task.retries() < 4) {
                  retry.add(new CrystalCage.Task(task.pos(), task.crystal(), task.retries() + 1));
               } else {
                  this.preview.remove(task.pos());
                  if (!ok && task.crystal()) {
                     this.crystalBases.remove(task.pos());
                  }

                  if (ok && !task.crystal()) {
                     this.placedObsidian.add(task.pos());
                  }
               }
            }

            this.queue.addAll(0, retry);
         } else {
            this.queue.clear();
         }
      }
   }

   private boolean placeObsidian(class_2338 pos) {
      if (!this.mc.field_1687.method_8320(pos).method_45474()) {
         return true;
      } else if (!BlockUtils.canPlaceBlock(pos, false, class_2246.field_10540)) {
         return false;
      } else {
         int slot = this.ensureHotbar(class_1802.field_8281, 0);
         if (slot < 0) {
            return false;
         } else {
            FindItemResult fir = new FindItemResult(slot, this.mc.field_1724.method_31548().method_5438(slot).method_7947());
            return BlockUtils.place(pos, fir, (Boolean)this.rotate.get(), 100, (Boolean)this.swingHand.get(), false, false);
         }
      }
   }

   private boolean placeCrystal(class_2338 pos) {
      class_2338 base = pos.method_10074();
      if (!this.mc.field_1687.method_8320(base).method_27852(class_2246.field_10540)
         && !this.mc.field_1687.method_8320(base).method_27852(class_2246.field_9987)) {
         return false;
      } else if (!this.mc.field_1687.method_8320(pos).method_45474()) {
         return true;
      } else {
         int slot = this.ensureHotbar(class_1802.field_8301, 1);
         if (slot < 0) {
            return false;
         } else {
            InvUtils.swap(slot, false);
            class_243 hitPos = class_243.method_24953(base).method_1031(0.0, 0.5, 0.0);
            class_3965 bhr = new class_3965(hitPos, class_2350.field_11036, base, false);
            BlockUtils.interact(bhr, class_1268.field_5808, (Boolean)this.swingHand.get());
            return true;
         }
      }
   }

   private int ensureHotbar(class_1792 item, int preferredSlot) {
      FindItemResult hotbar = InvUtils.findInHotbar(new class_1792[]{item});
      if (hotbar.found() && hotbar.isHotbar() && hotbar.slot() >= 0 && hotbar.slot() <= 8) {
         return hotbar.slot();
      } else {
         FindItemResult any = InvUtils.find(new class_1792[]{item});
         if (any.found() && any.isMain()) {
            int target = preferredSlot;

            for (int i = 0; i < 9; i++) {
               if (this.mc.field_1724.method_31548().method_5438(i).method_7960()) {
                  target = i;
                  break;
               }
            }

            InvUtils.move().from(any.slot()).toHotbar(target);
            return target;
         } else {
            return -1;
         }
      }
   }

   private void clear() {
      this.queue.clear();
      this.preview.clear();
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         for (class_2338 crystalPos : this.crystalBases) {
            for (class_1511 entity : this.mc.field_1687.method_8390(class_1511.class, new class_238(crystalPos).method_1014(0.5), e -> true)) {
               this.mc.field_1761.method_2918(this.mc.field_1724, entity);
            }
         }

         for (class_2338 pos : this.placedObsidian) {
            if (this.mc.field_1687.method_8320(pos).method_27852(class_2246.field_10540)) {
               BlockUtils.breakBlock(pos, (Boolean)this.swingHand.get());
            }
         }

         this.placedObsidian.clear();
         this.crystalBases.clear();
         this.info("Cleared previous structure.", new Object[0]);
      }
   }

   @EventHandler
   private void onRender3D(Render3DEvent event) {
      if ((Boolean)this.showPreview.get() && !this.preview.isEmpty() && this.mc.field_1687 != null) {
         Set<class_2338> crystals = new HashSet<>(this.crystalBases);

         for (class_2338 pos : this.preview) {
            Color color = crystals.contains(pos) ? new Color(255, 120, 40, 110) : (Color)this.cageColor.get();
            event.renderer.box(new class_238(pos), color, color, ShapeMode.Sides, 0);
         }
      }
   }

   public static enum CrystalLayout {
      Corners4,
      Ring8,
      Top4,
      None;
   }

   private static record Task(class_2338 pos, boolean crystal, int retries) {
   }
}
