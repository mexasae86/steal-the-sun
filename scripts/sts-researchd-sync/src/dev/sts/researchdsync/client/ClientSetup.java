package dev.sts.researchdsync.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;

/** Client only, so that a dedicated server never loads these classes. */
public final class ClientSetup {
    private ClientSetup() {}

    public static void register(IEventBus bus) {
        bus.addListener(RegisterClientTooltipComponentFactoriesEvent.class,
                event -> event.register(Unlocks.Icons.class, icons -> new Unlocks.IconsView(icons.items())));
    }
}
