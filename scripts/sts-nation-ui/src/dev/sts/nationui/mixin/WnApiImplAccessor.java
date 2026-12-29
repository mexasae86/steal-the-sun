package dev.sts.nationui.mixin;

import dev.tacyeet.warringnations.WnWorldState;
import java.util.function.Supplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Голосования за войну мод держит только в памяти сервера, и API их не отдает. */
@Mixin(targets = "dev.tacyeet.warringnations.WnApiImpl", remap = false)
public interface WnApiImplAccessor {
    @Accessor("state")
    Supplier<WnWorldState> sts$state();
}
