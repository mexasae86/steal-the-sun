package dev.sts.researchdsync.mixin;

import com.portingdeadmods.researchd.client.impl.info.methods.ConsumePackResearchMethodWidget;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Researchd shows the time per science pack in ticks ("x 200t"). Show seconds, as Factorio does ("x 10s"). */
@Mixin(value = ConsumePackResearchMethodWidget.class, remap = false)
public abstract class ConsumePackResearchMethodWidgetMixin {
    @Shadow @Final public int duration;

    /** 200 ticks = "10", 210 ticks = "10.5" */
    @Unique
    private static String sts$seconds(int ticks) {
        return ticks % 20 == 0 ? Integer.toString(ticks / 20) : Double.toString(ticks / 20.0);
    }

    // the constructor measures the text, renderWidget draws it
    @Redirect(
            method = {"<init>", "renderWidget"},
            at = @At(value = "INVOKE", target = "Ljava/lang/String;formatted([Ljava/lang/Object;)Ljava/lang/String;"),
            remap = false)
    private String sts$label(String format, Object[] ticks) {
        return " x " + sts$seconds((Integer) ticks[0]) + "s";
    }

    // the first formatted call in the tooltip is the pack count, the second is the time
    @Redirect(
            method = "renderTooltip",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;formatted([Ljava/lang/Object;)Ljava/lang/String;", ordinal = 1),
            remap = false)
    private String sts$tooltipTime(String format, Object[] ticks) {
        return sts$seconds((Integer) ticks[0]);
    }

    @ModifyConstant(method = "renderTooltip", constant = @Constant(stringValue = " tick"), remap = false)
    private String sts$second(String text) {
        return sts$unit();
    }

    @ModifyConstant(method = "renderTooltip", constant = @Constant(stringValue = " ticks"), remap = false)
    private String sts$secondsWord(String text) {
        return sts$unit();
    }

    @Unique
    private String sts$unit() {
        return this.duration == 20 ? " second" : " seconds";
    }
}
