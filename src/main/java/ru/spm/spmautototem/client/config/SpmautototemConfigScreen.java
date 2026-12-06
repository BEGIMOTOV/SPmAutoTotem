package ru.spm.spmautototem.client.config;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class SpmautototemConfigScreen extends Screen {
   private final Screen parent;
   private final AutototemConfig draft;
   private boolean warnedAboutUnsavedChanges;

   public SpmautototemConfigScreen(Screen parent) {
      super(Component.translatable("spmautototem.screen.title"));
      this.parent = parent;
      this.draft = AutototemConfig.get().copy();
   }

   @Override
   protected void init() {
      int left = this.width / 2 - 100;
      int top = this.height / 4;
      this.addRenderableWidget(Button.builder(this.enabledText(), button -> {
         this.draft.setEnabled(!this.draft.enabled());
         this.warnedAboutUnsavedChanges = false;
         button.setMessage(this.enabledText());
      }).bounds(left, top, 200, 20).build());
      int y = top + 24;
      this.addRenderableWidget(Button.builder(this.modeText(), button -> {
         this.draft.setMode(this.draft.mode().next());
         this.warnedAboutUnsavedChanges = false;
         button.setMessage(this.modeText());
      }).bounds(left, y, 200, 20).build());
      y += 24;
      this.addRenderableWidget(new SpmautototemConfigScreen.HealthSliderWidget(left, y, 200, 20));
      y += 24;
      this.addRenderableWidget(Button.builder(this.hotbarSwapText(), button -> {
         this.draft.setHotbarSwap(!this.draft.hotbarSwap());
         this.warnedAboutUnsavedChanges = false;
         this.rebuildWidgets();
      }).bounds(left, y, 200, 20).build());
      y += 24;
      if (this.draft.hotbarSwap()) {
         this.addRenderableWidget(new SpmautototemConfigScreen.HotbarSlotSliderWidget(left, y, 200, 20));
         y += 24;
      }

      y += 12;
      this.addRenderableWidget(Button.builder(Component.translatable("spmautototem.button.reset"), button -> {
         AutototemConfig defaults = AutototemConfig.defaults();
         this.draft.setEnabled(defaults.enabled());
         this.draft.setMode(defaults.mode());
         this.draft.setHealthThreshold(defaults.healthThreshold());
         this.draft.setHotbarSwap(defaults.hotbarSwap());
         this.draft.setHotbarSlot(defaults.hotbarSlot());
         this.warnedAboutUnsavedChanges = false;
         this.rebuildWidgets();
      }).bounds(left, y, 98, 20).build());
      this.addRenderableWidget(Button.builder(Component.translatable("spmautototem.button.save"), button -> {
         AutototemConfig.replace(this.draft.copy());
         this.rawClose();
      }).bounds(left + 102, y, 98, 20).build());
      y += 24;
      this.addRenderableWidget(
         Button.builder(Component.translatable("spmautototem.button.back"), button -> this.attemptClose()).bounds(left, y, 200, 20).build()
      );
   }

   @Override
   public void onClose() {
      this.attemptClose();
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   public boolean keyPressed(KeyEvent input) {
      if (input.isEscape()) {
         this.attemptClose();
         return true;
      } else {
         return super.keyPressed(input);
      }
   }

   private void attemptClose() {
      if (this.hasUnsavedChanges() && !this.warnedAboutUnsavedChanges) {
         this.warnedAboutUnsavedChanges = true;
      } else {
         this.rawClose();
      }
   }

   private void rawClose() {
      this.minecraft.gui.setScreen(this.parent);
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
      context.fill(0, 0, this.width, this.height, -1879048192);
      context.centeredText(this.font, this.title, this.width / 2, 20, -1);
      context.centeredText(this.font, Component.translatable("spmautototem.server_only"), this.width / 2, 40, -5592406);
      super.extractRenderState(context, mouseX, mouseY, delta);
      if (this.warnedAboutUnsavedChanges && this.hasUnsavedChanges()) {
         Component warning = Component.literal("вы не сохранились");
         int textWidth = this.font.width(warning);
         int x = this.width / 2 - textWidth / 2 - 6;
         int y = this.height / 4 - 18;
         context.fill(x, y - 4, x + textWidth + 12, y + 14, -1442840576);
         context.centeredText(this.font, warning, this.width / 2, y, -43691);
      }
   }

   private Component enabledText() {
      return Component.translatable("spmautototem.option.enabled", new Object[]{yesNo(this.draft.enabled())});
   }

   private Component modeText() {
      return Component.translatable("spmautototem.option.mode", new Object[]{modeName(this.draft.mode())});
   }

   private Component hotbarSwapText() {
      return Component.translatable("spmautototem.option.hotbar_swap", new Object[]{checkbox(this.draft.hotbarSwap())});
   }

   private static Component yesNo(boolean value) {
      return Component.translatable(value ? "spmautototem.value.yes" : "spmautototem.value.no");
   }

   private static String checkbox(boolean value) {
      return value ? "[x]" : "[ ]";
   }

   private static Component modeName(AutototemConfig.Mode mode) {
      return Component.translatable(mode == AutototemConfig.Mode.ALWAYS ? "spmautototem.mode.always" : "spmautototem.mode.low_health");
   }

   private static double toSliderValue(double threshold) {
      return (Mth.clamp(threshold, 1.0, 20.0) - 1.0) / 19.0;
   }

   private static double toHotbarSlotSliderValue(int hotbarSlot) {
      return Mth.clamp(hotbarSlot, 0, 8) / 8.0;
   }

   private boolean hasUnsavedChanges() {
      AutototemConfig saved = AutototemConfig.get();
      return saved.enabled() != this.draft.enabled()
         || saved.mode() != this.draft.mode()
         || Double.compare(saved.healthThreshold(), this.draft.healthThreshold()) != 0
         || saved.hotbarSwap() != this.draft.hotbarSwap()
         || saved.hotbarSlot() != this.draft.hotbarSlot();
   }

   private final class HealthSliderWidget extends AbstractSliderButton {
      private HealthSliderWidget(int x, int y, int width, int height) {
         super(x, y, width, height, Component.empty(), SpmautototemConfigScreen.toSliderValue(SpmautototemConfigScreen.this.draft.healthThreshold()));
         this.updateMessage();
      }

      @Override
      protected void updateMessage() {
         this.setMessage(
            Component.translatable("spmautototem.option.health_threshold", new Object[]{(int)SpmautototemConfigScreen.this.draft.healthThreshold()})
         );
      }

      @Override
      protected void applyValue() {
         double threshold = Math.round(Mth.lerp(this.value, 1.0, 20.0));
         SpmautototemConfigScreen.this.draft.setHealthThreshold(threshold);
         SpmautototemConfigScreen.this.warnedAboutUnsavedChanges = false;
         this.updateMessage();
      }
   }

   private final class HotbarSlotSliderWidget extends AbstractSliderButton {
      private HotbarSlotSliderWidget(int x, int y, int width, int height) {
         super(x, y, width, height, Component.empty(), SpmautototemConfigScreen.toHotbarSlotSliderValue(SpmautototemConfigScreen.this.draft.hotbarSlot()));
         this.updateMessage();
      }

      @Override
      protected void updateMessage() {
         this.setMessage(Component.translatable("spmautototem.option.hotbar_slot", new Object[]{SpmautototemConfigScreen.this.draft.hotbarSlot() + 1}));
      }

      @Override
      protected void applyValue() {
         int hotbarSlot = (int)Math.round(Mth.lerp(this.value, 0.0, 8.0));
         SpmautototemConfigScreen.this.draft.setHotbarSlot(hotbarSlot);
         SpmautototemConfigScreen.this.warnedAboutUnsavedChanges = false;
         this.updateMessage();
      }
   }
}
