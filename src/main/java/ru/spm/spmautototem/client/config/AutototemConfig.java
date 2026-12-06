package ru.spm.spmautototem.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Mth;

public final class AutototemConfig {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("spmautototem.json");
   private static AutototemConfig instance = defaults();
   private boolean enabled = true;
   private AutototemConfig.Mode mode = AutototemConfig.Mode.ALWAYS;
   private double healthThreshold = 10.0;
   private boolean hotbarSwap;
   private int hotbarSlot;

   public static void load() {
      if (!Files.exists(CONFIG_PATH)) {
         save();
      } else {
         try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            instance = (AutototemConfig)GSON.fromJson(reader, AutototemConfig.class);
            if (instance == null) {
               instance = defaults();
            }

            instance.normalize();
         } catch (IOException var5) {
            instance = defaults();
         }
      }
   }

   public static void save() {
      try {
         Files.createDirectories(CONFIG_PATH.getParent());

         try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
            GSON.toJson(instance, writer);
         }
      } catch (IOException var5) {
      }
   }

   public static AutototemConfig get() {
      return instance;
   }

   public static void replace(AutototemConfig config) {
      instance = config;
      instance.normalize();
      save();
   }

   public static AutototemConfig defaults() {
      return new AutototemConfig();
   }

   public boolean enabled() {
      return this.enabled;
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
   }

   public AutototemConfig.Mode mode() {
      return this.mode;
   }

   public void setMode(AutototemConfig.Mode mode) {
      this.mode = mode;
   }

   public double healthThreshold() {
      return this.healthThreshold;
   }

   public void setHealthThreshold(double healthThreshold) {
      this.healthThreshold = Mth.clamp(healthThreshold, 1.0, 20.0);
   }

   public boolean hotbarSwap() {
      return this.hotbarSwap;
   }

   public void setHotbarSwap(boolean hotbarSwap) {
      this.hotbarSwap = hotbarSwap;
   }

   public int hotbarSlot() {
      return this.hotbarSlot;
   }

   public void setHotbarSlot(int hotbarSlot) {
      this.hotbarSlot = Mth.clamp(hotbarSlot, 0, 8);
   }

   public AutototemConfig copy() {
      AutototemConfig copy = new AutototemConfig();
      copy.enabled = this.enabled;
      copy.mode = this.mode;
      copy.healthThreshold = this.healthThreshold;
      copy.hotbarSwap = this.hotbarSwap;
      copy.hotbarSlot = this.hotbarSlot;
      return copy;
   }

   private void normalize() {
      if (this.mode == null) {
         this.mode = AutototemConfig.Mode.ALWAYS;
      }

      this.setHealthThreshold(this.healthThreshold);
      this.setHotbarSlot(this.hotbarSlot);
   }

   public static enum Mode {
      ALWAYS,
      LOW_HEALTH;

      public AutototemConfig.Mode next() {
         return this == ALWAYS ? LOW_HEALTH : ALWAYS;
      }
   }
}
