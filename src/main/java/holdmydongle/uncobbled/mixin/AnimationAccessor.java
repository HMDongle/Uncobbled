package holdmydongle.uncobbled.mixin;

import gg.generations.rarecandy.pokeutils.SkeletalTransform;
import gg.generations.rarecandy.renderer.animation.Animation;
import gg.generations.rarecandy.renderer.animation.Skeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = Animation.class, remap = false)
public interface AnimationAccessor {
    @Accessor("skeleton") Skeleton uncobbled$skeleton();
    @Accessor("rootOffset") SkeletalTransform uncobbled$rootOffset();
    @Accessor("ignoreScaling") boolean uncobbled$ignoreScaling();
}
