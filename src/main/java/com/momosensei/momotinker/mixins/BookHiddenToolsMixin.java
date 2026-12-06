package com.momosensei.momotinker.mixins;

import com.momosensei.momotinker.register.MomotinkerTools;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.client.book.sectiontransformer.AbstractTagInjectingTransformer;
import slimeknights.tconstruct.library.client.book.sectiontransformer.ToolTagInjectorTransformer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

@Mixin(value = AbstractTagInjectingTransformer.class, remap = false)
public abstract class BookHiddenToolsMixin {
    @Inject(method = "getTagEntries", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
    @SuppressWarnings({"ConstantValue", "ConstantConditions"})
    private void momotinker$filterTools(TagKey<?> tag, CallbackInfoReturnable<Iterator<?>> cir) {
        if (!((Object) this instanceof ToolTagInjectorTransformer)) {
            return;
        }
        Set<Item> hiddenTools = Set.of(MomotinkerTools.laevateinn.get());
        List<Object> visible = new ArrayList<>();
        Iterator<?> entries = cir.getReturnValue();
        while (entries.hasNext()) {
            Object entry = entries.next();
            if (entry instanceof Item item && hiddenTools.contains(item)) {
                continue;
            }
            visible.add(entry);
        }
        cir.setReturnValue(visible.iterator());
    }
}
