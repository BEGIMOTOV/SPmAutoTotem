package ru.spm.spmautototem.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import ru.spm.spmautototem.client.config.AutototemConfig;

public final class SpmautototemClient implements ClientModInitializer {
   public static final String MOD_ID = "spmautototem";
   private static final Set<String> ALLOWED_HOSTS = Set.of("spm.spworlds.ru", "spm.spworlds.org");
   private static boolean unsupportedServerToastShown;
   private static KeyMapping toggleKeyBinding;

   @Override
   public void onInitializeClient() {
      AutototemConfig.load();
      toggleKeyBinding = KeyMappingHelper.registerKeyMapping(new KeyMapping(
         "key.spmautototem.toggle",
         InputConstants.UNKNOWN.getValue(),
         Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"))
      ));
      ClientTickEvents.END_CLIENT_TICK.register(SpmautototemClient::onClientTick);
   }

   private static void onClientTick(Minecraft client) {
      if (client.player == null || client.gameMode == null) {
         unsupportedServerToastShown = false;
         return;
      }

      while (toggleKeyBinding.consumeClick()) {
         toggleEnabled(client);
      }

      AutototemConfig config = AutototemConfig.get();
      if (!config.enabled()) {
         return;
      }

      if (!isSupportedServer(client)) {
         maybeShowUnsupportedServerToast(client);
         return;
      }

      unsupportedServerToastShown = false;
      if (!(client.player.containerMenu instanceof InventoryMenu menu) || !shouldSwapForMode(client, config)) {
         return;
      }

      int button = missingTargetButton(client, config);
      if (button >= 0) {
         Slot slot = findTotemSlot(menu, client.player.getInventory());
         if (slot != null) {
            client.gameMode.handleContainerInput(menu.containerId, slot.index, button, ContainerInput.SWAP, client.player);
         }
      }
   }

   private static boolean shouldSwapForMode(Minecraft client, AutototemConfig config) {
      if (config.mode() == AutototemConfig.Mode.ALWAYS) {
         return true;
      } else {
         double health = client.player.getHealth() + client.player.getAbsorptionAmount();
         return health <= config.healthThreshold();
      }
   }

   private static int missingTargetButton(Minecraft client, AutototemConfig config) {
      if (config.hotbarSwap() && !client.player.getInventory().getItem(config.hotbarSlot()).is(Items.TOTEM_OF_UNDYING)) {
         return config.hotbarSlot();
      } else {
         return !client.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING) ? Inventory.SLOT_OFFHAND : -1;
      }
   }

   private static Slot findTotemSlot(AbstractContainerMenu handler, Inventory inventory) {
      for (Slot slot : handler.slots) {
         if (slot.container == inventory
            && slot.getContainerSlot() >= Inventory.getSelectionSize()
            && slot.getContainerSlot() < Inventory.INVENTORY_SIZE
            && slot.hasItem()
            && slot.getItem().is(Items.TOTEM_OF_UNDYING)) {
            return slot;
         }
      }

      return null;
   }

   private static void toggleEnabled(Minecraft client) {
      AutototemConfig config = AutototemConfig.get();
      config.setEnabled(!config.enabled());
      AutototemConfig.save();
      client.gui.chatListener()
         .handleSystemMessage(
            Component.translatable(config.enabled() ? "spmautototem.chat.enabled" : "spmautototem.chat.disabled")
               .withStyle(config.enabled() ? ChatFormatting.GREEN : ChatFormatting.RED),
            false
         );
   }

   public static boolean isSupportedServer(Minecraft client) {
      ServerData info = client.getCurrentServer();
      if (info != null && info.ip != null) {
         String host = info.ip.toLowerCase(Locale.ROOT).trim();
         int colonIndex = host.indexOf(':');
         if (colonIndex >= 0) {
            host = host.substring(0, colonIndex);
         }

         return ALLOWED_HOSTS.contains(host);
      } else {
         return false;
      }
   }

   private static void maybeShowUnsupportedServerToast(Minecraft client) {
      if (!unsupportedServerToastShown) {
         unsupportedServerToastShown = true;
         client.gui.toastManager()
            .addToast(
               new SystemToast(
                  SystemToastId.PERIODIC_NOTIFICATION, Component.translatable("spmautototem.toast.title"), Component.translatable("spmautototem.server_only")
               )
            );
      }
   }
}
