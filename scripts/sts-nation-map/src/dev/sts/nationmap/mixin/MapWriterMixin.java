package dev.sts.nationmap.mixin;

import dev.sts.nationmap.NationMapClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xaero.map.MapWriter;
import xaero.map.region.MapTile;

/** setLoaded(true) is the last thing MapWriter does to a tile it has just written from a loaded chunk. */
@Mixin(value = MapWriter.class, remap = false)
public abstract class MapWriterMixin {
    @Redirect(method = "writeChunk", at = @At(value = "INVOKE", target = "Lxaero/map/region/MapTile;setLoaded(Z)V"))
    private void sts$tileWritten(MapTile tile, boolean loaded) {
        tile.setLoaded(loaded);
        NationMapClient.written(tile);
    }
}
