package co.silicontent.teufel.mixin.passive;

import co.silicontent.teufel.TeufelMod;
import co.silicontent.teufel.item.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.function.Predicate;

@Mixin(Animal.class)
public abstract class HostileAnimalMixin extends AgeableMob {
	/**
	 * A list of goals shared between the entity's passive and hostile states.
	 */
	@Unique
	private ArrayList<WrappedGoal> commonGoals;

	/**
	 * A list of goals the entity has when it is hostile.
	 */
	@Unique
	private ArrayList<WrappedGoal> hostileGoals;

	/**
	 * A list of goals the entity has when it is passive.
	 */
	@Unique
	private ArrayList<WrappedGoal> passiveGoals;

	@Unique
	private boolean passive;

	protected HostileAnimalMixin(EntityType<? extends AgeableMob> type, Level level) {
		super(type, level);
	}

	// GOAL HANDLING ==============================================================================

	/**
	 * This method is overwritten by subclasses to add their own goals into each of the three defined goal lists.
	 */
	@Unique
	public void populateGoals() {}

	/**
	 * Initializes and adds the default goals to the entity. This sets up the three goal lists and the entity's
	 * target before adding the required goals to the entity's goal selector, enabling it to function.
	 */
	@Override
	protected void registerGoals() {
		// initialize goal lists
		this.setCommonGoals(new ArrayList<>());
		this.setHostileGoals(new ArrayList<>());
		this.setPassiveGoals(new ArrayList<>());

		// populate goal lists
		// TODO: allow for subclasses to change mustSee flag
		this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
		this.populateGoals();

		// add goals to the selector
		this.updateGoalSelector(this.getCommonGoals());
		// turn entity passive if previous state was passive
		if (this.isPassive()) {
			this.updateGoalSelector(this.getPassiveGoals());
		}
		else {
			updateGoalSelector(this.getHostileGoals());
		}
	}

	/**
	 * Taking in a list of goals (passive or hostile), this method removes goals that are not in this list or the
	 * common list, then adds the new list of goals to the goal selector. This enables the entity to switch between
	 * different modes.
	 * @param goals a list of goals to be added to the entity
	 */
	@Unique
	private void updateGoalSelector(ArrayList<WrappedGoal> goals) {
		// remove goals that aren't in the given list or aren't common goals
		this.removeWrappedGoals(g -> !(goals.contains(g) || this.getCommonGoals().contains(g)));
		// add goals from given list
		for (WrappedGoal g : goals) {
			this.goalSelector.addGoal(g.getPriority(), g.getGoal());
		}
	}

	/**
	 * Modified version of {@code removeAllGoals()} in {@link GoalSelector} that checks {@link WrappedGoal} objects
	 * instead of {@link Goal} objects. This is because the goal lists contained here hold {@link WrappedGoal}
	 * objects, which isn't easily compatible with my implementation of behavior switching.
	 * @param predicate the condition to test each goal against
	 */
	@Unique
	public void removeWrappedGoals(final Predicate<WrappedGoal> predicate) {
		this.goalSelector.getAvailableGoals().removeIf(predicate);
	}

	// BEHAVIOR SWITCHING =========================================================================
	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void addPassiveData(ValueOutput output, CallbackInfo ci) {
		output.putBoolean("Passive", this.isPassive());
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void getPassiveData(ValueInput input, CallbackInfo ci) {
		this.setPassive(input.getBooleanOr("Passive", false));
	}

	/**
	 * This method allows for the entity to switch between different behavior states based on some list of
	 * goals (usually either passive or hostile goals). This is done using some item, which is consumed upon
	 * interaction and flips the entity's passive flag.
	 * @param newGoals the new list of goals to be swapped into the goal selector
	 * @param player the {@link Player} that interacted with the entity
	 * @param stack the {@link ItemStack} that the player is holding in the hand that interacted
	 */
	@Unique
	private void switchBehaviorState(ArrayList<WrappedGoal> newGoals, Player player, ItemStack stack) {
		updateGoalSelector(newGoals);

		// DEBUG
		for (WrappedGoal g : this.goalSelector.getAvailableGoals()) {
			TeufelMod.LOGGER.info("{}", g.getGoal());
		}
		TeufelMod.LOGGER.info("");

		stack.consume(1, player);
		// flip the passive flag
		this.setPassive(!this.isPassive());
	}

	/**
	 * Checks for the use of a peace/pain essence to enable switching between passive and hostile states.
	 * @param player the {@link Player} that interacted with the entity
	 * @param hand the {@link InteractionHand} used to interact with the entity, not used in this injection
	 * @param cir the callback info returned, not used in this injection
	 */
	@Inject(method = "mobInteract", at = @At("HEAD"))
	private void interactWithEssence(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		ItemStack stack = player.getItemInHand(hand);
		// ensure this happens server-side
		if (player instanceof ServerPlayer) {
			if (stack.is(ModItems.PEACE_ESSENCE) && !this.isPassive()) {
				this.switchBehaviorState(this.getPassiveGoals(), player, stack);
			} else if (stack.is(ModItems.PAIN_ESSENCE) && this.isPassive()) {
				this.switchBehaviorState(this.getHostileGoals(), player, stack);
			}
		}
	}

	// GETTERS ====================================================================================
	@Unique
	public ArrayList<WrappedGoal> getCommonGoals() {
		return this.commonGoals;
	}

	@Unique
	public ArrayList<WrappedGoal> getHostileGoals() {
		return this.hostileGoals;
	}

	@Unique
	public ArrayList<WrappedGoal> getPassiveGoals() {
		return this.passiveGoals;
	}

	@Unique
	public boolean isPassive() {
		return this.passive;
	}

	// SETTERS ====================================================================================
	@Unique
	public void setCommonGoals(ArrayList<WrappedGoal> goals) {
		this.commonGoals = goals;
	}

	@Unique
	public void setHostileGoals(ArrayList<WrappedGoal> goals) {
		this.hostileGoals = goals;
	}

	@Unique
	public void setPassiveGoals(ArrayList<WrappedGoal> goals) {
		this.passiveGoals = goals;
	}

	@Unique
	public void setPassive(boolean passive) {
		this.passive = passive;
	}
}
