package com.example.blockbody;

import com.example.blockbody.menu.BodyCraftingMenu;
import com.example.blockbody.menu.BodyMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    private ModMenus() {}

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, BlockBody.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<BodyMenu>> BODY =
            MENUS.register("body", () -> IMenuTypeExtension.create(
                    (windowId, inventory, data) -> new BodyMenu(windowId, inventory)));

    public static final DeferredHolder<MenuType<?>, MenuType<BodyCraftingMenu>> CRAFTING =
            MENUS.register("crafting", () -> IMenuTypeExtension.create(
                    (windowId, inventory, data) -> new BodyCraftingMenu(windowId, inventory)));

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
