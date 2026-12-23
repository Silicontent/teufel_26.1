package co.silicontent.teufel.mixin.passive;

import co.silicontent.teufel.TeufelMod;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractCow.class)
public abstract class CowMixin extends HostileAnimalMixin {
	protected CowMixin(EntityType<? extends Animal> type, Level level) {
		super(type, level);
	}

	/**
	 * @author Silicontent (teufel)
	 * @reason Modifies entity attributes to allow for hostile behavior.
	 */
	@Overwrite
	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, 10.0)
				.add(Attributes.MOVEMENT_SPEED, 0.2F)
				.add(Attributes.ATTACK_DAMAGE, 10.0f);
	}

	@Override
	public void populateGoals() {
		this.getCommonGoals().add(new WrappedGoal(0, new FloatGoal(this)));
		//this.getCommonGoals().add(new WrappedGoal(4, new FollowParentGoal((Animal) this, 1.25)));
		this.getCommonGoals().add(new WrappedGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0)));
		this.getCommonGoals().add(new WrappedGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F)));
		this.getCommonGoals().add(new WrappedGoal(7, new RandomLookAroundGoal(this)));

		this.getHostileGoals().add(new WrappedGoal(1, new MeleeAttackGoal(this, 3.0, true)));

		this.getPassiveGoals().add(new WrappedGoal(1, new PanicGoal(this, 2.0)));
		//this.getPassiveGoals().add(new WrappedGoal(2, new BreedGoal(this, 1.0)));
		this.getPassiveGoals().add(new WrappedGoal(3, new TemptGoal(this, 1.25, i -> i.is(ItemTags.COW_FOOD), false)));
	}

	@Inject(method = "registerGoals", at = @At("HEAD"))
	private void initGoals(CallbackInfo ci) {
		/*
		This call is required to make all the goal stuff work. As far as I'm aware, it should work without
		this call to registerGoals(), but apparently Minecraft disagrees with me. Alternatively, registerGoals()
		can be overwritten with @Overwrite, but this skips one of those tags and uses basic injection instead.

		TODO: figure out how to get a registerGoals() call without defining it every time like this
		 */
		super.registerGoals();
	}
}
