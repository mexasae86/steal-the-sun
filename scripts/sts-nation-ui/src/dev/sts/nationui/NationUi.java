package dev.sts.nationui;

import dev.ftb.mods.ftblibrary.ui.IScreenWrapper;
import dev.sts.nationui.NationScreen.Tab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Наши экраны вместо экранов Warring Nations и меню команды FTB Teams. Кнопки и клавиши остаются прежними. */
@Mod(value = "sts_nation_ui", dist = Dist.CLIENT)
public final class NationUi {
    private static final String WN = "dev.tacyeet.warringnations.client.screen.";
    private static final String RESEARCH_TEAM = "com.portingdeadmods.researchd.client.screens.team.";
    private static final String FTB = "dev.ftb.mods.ftbteams.client.gui.";

    public NationUi(IEventBus bus, ModContainer mod) {
        mod.registerConfig(ModConfig.Type.CLIENT, Settings.SPEC);
        bus.addListener(RegisterGuiLayersEvent.class, event ->
            event.registerAboveAll(ResourceLocation.fromNamespaceAndPath("sts_nation_ui", "war"), (graphics, delta) -> WarHud.draw(graphics)));
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Opening.class, NationUi::replace);
        NeoForge.EVENT_BUS.addListener(CustomizeGuiOverlayEvent.BossEventProgress.class, event -> {
            // Полоса "X vs Y" самого мода: то же самое, но без таймера
            if (WarHud.isWarBar(event.getBossEvent().getName().getString())) event.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener(ClientChatReceivedEvent.System.class, event -> {
            if (Nations.voteNoise(event.getMessage().getString())) {
                event.setCanceled(true);
                return;
            }
            Nations.answerConfirm(event.getMessage().getString());
            if (!event.isOverlay() && Nations.awaitsReply() && Minecraft.getInstance().screen instanceof NationScreen screen) screen.reply(event.getMessage());
        });
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> {
            ServerData.clear();
            WarHud.forget();
            Research.forget();
        });
    }

    private static void replace(ScreenEvent.Opening event) {
        Screen next = event.getNewScreen();
        if (next instanceof IScreenWrapper wrapper) {
            String name = wrapper.getGui().getClass().getName();
            if (name.equals(FTB + "MyTeamScreen") || name.equals(FTB + "CreatePartyScreen")) event.setNewScreen(NationScreen.reopened());
            return;
        }
        if (next != null && next.getClass().getName().startsWith(RESEARCH_TEAM)) {
            event.setNewScreen(new NationScreen(Tab.MEMBERS)); // команда исследований — это нация, отдельно в нее не вступают
            return;
        }
        if (next == null || !next.getClass().getName().startsWith(WN)) return;
        event.setNewScreen(new NationScreen(switch (next.getClass().getSimpleName()) {
            case "WarDashboardScreen", "PeaceManagementScreen" -> Tab.WAR;
            case "WarDeclarationScreen", "DiplomacyScreen", "WnNationLeaderboardScreen" -> Tab.DIPLOMACY;
            case "WnNationSettingsScreen" -> Tab.SETTINGS;
            case "WnNationRolesScreen", "WnApplicantsScreen" -> Tab.MEMBERS;
            case "BannerPainterScreen", "WnPremadeBannerPickerScreen" -> Tab.BANNER;
            default -> Tab.NATION;
        }));
    }
}
