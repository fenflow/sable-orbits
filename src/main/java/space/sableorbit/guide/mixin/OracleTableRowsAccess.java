package space.sableorbit.guide.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import rearth.oracle.ui.widgets.LabelWidget;

import java.util.List;

@Pseudo
@Mixin(targets = "rearth.oracle.ui.widgets.TableWidget", remap = false)
public interface OracleTableRowsAccess {
    @Accessor("rows")
    List<List<LabelWidget>> sableorbits$tableRows();
}
