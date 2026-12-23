package ctn.stoneadventure.common.menu;

import ctn.stoneadventure.common.component.BeadInfo;
import ctn.stoneadventure.common.component.ForgeData;
import ctn.stoneadventure.common.component.SaBeadRegistry;
import ctn.stoneadventure.common.entity.block.StoneSmithingTableBlockEntity;
import ctn.stoneadventure.common.item.StoneHeartItem;
import ctn.stoneadventure.common.stone_heart.StoneHeartData;
import ctn.stoneadventure.datagen.SaTags;
import ctn.stoneadventure.init.SaBlocks;
import ctn.stoneadventure.init.SaDataComponents;
import ctn.stoneadventure.init.SaItems;
import ctn.stoneadventure.init.SaMenuTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class StoneSmithingTableMenu extends AbstractContainerMenu {
	//region 字段与构造
	private static final Map<String, String> ATTRIBUTE_NAMES = new LinkedHashMap<>();
	private final ContainerLevelAccess access;
	private final IItemHandlerModifiable inventory;

	public StoneSmithingTableMenu(int containerId, Inventory playerInventory, IItemHandlerModifiable inventory, ContainerLevelAccess access) {
		super(SaMenuTypes.STONE_SMITHING_TABLE.get(), containerId);
		this.access = access;
		this.inventory = inventory;
		addSlot(new SlotItemHandler(inventory, 0, 29, 44) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(SaItems.STONE_HEART.get())
					|| stack.is(SaTags.ScItems.FORGE_WEAPON_LV4)
					|| stack.is(SaTags.ScItems.FORGE_ARMOR_LV4);
			}

			@Override
			public void setChanged() {
				super.setChanged();
				StoneSmithingTableMenu.this.updateOutput();
			}
		});
		addSlot(
			new SlotItemHandler(inventory, 1, 73, 44) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return isStoneHeartUpgradeMaterial(stack)
						|| SaBeadRegistry.isBead(stack)
						|| SaBeadRegistry.isExpansionSlab(stack)
						|| SaBeadRegistry.isSolidifiedSlab(stack)
						|| SaBeadRegistry.isAdvancedExpansionSlab(stack);
				}

				@Override
				public void setChanged() {
					super.setChanged();
					StoneSmithingTableMenu.this.updateOutput();
				}
			}
		);
		addSlot(new SlotItemHandler(inventory, 2, 131, 44) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}

			@Override
			public void onTake(Player player, ItemStack stack) {
				player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
				StoneSmithingTableMenu.this.consumeInputs();
				super.onTake(player, stack);
			}
		});

		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
			}
		}

		for (int col = 0; col < 9; col++) {
			addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
		}
	}

	public StoneSmithingTableMenu(int containerId, Inventory playerInventory, FriendlyByteBuf data) {
		this(containerId, playerInventory, new ItemStackHandler(3), ContainerLevelAccess.NULL);
	}

	//endregion

	//region 产物计算
	private void updateOutput() {
		ItemStack weapon = this.inventory.getStackInSlot(0);
		ItemStack addition = this.inventory.getStackInSlot(1);
		ItemStack result = computeResult(weapon, addition);
		this.inventory.setStackInSlot(2, result);
	}

	/** 按武器已记录的锻造数据与追加材料计算产物，任一条件不满足时返回空物品。 */
	private ItemStack computeResult(ItemStack weapon, ItemStack addition) {
		if (weapon.isEmpty() || addition.isEmpty()) {
			return ItemStack.EMPTY;
		}

		if (weapon.is(SaItems.STONE_HEART.get())) {
			return computeStoneHeartResult(weapon, addition);
		}

		boolean isWeapon = weapon.is(SaTags.ScItems.FORGE_WEAPON_LV4);
		boolean isArmor = weapon.is(SaTags.ScItems.FORGE_ARMOR_LV4);
		if (!isWeapon && !isArmor) {
			return ItemStack.EMPTY;
		}

		ForgeData data = (ForgeData)weapon.getOrDefault(SaDataComponents.FORGE_DATA.get(), ForgeData.EMPTY);
		if (SaBeadRegistry.isExpansionSlab(addition)) {
			if (data.expansionTimes() >= 3) {
				return ItemStack.EMPTY;
			}

			ItemStack result = weapon.copy();
			ForgeData newData = data.withExpansion();
			result.set(SaDataComponents.FORGE_DATA.get(), newData);
			updateLore(result, newData);
			return result;
		}

		if (SaBeadRegistry.isAdvancedExpansionSlab(addition)) {
			if (data.advancedExpansionTimes() >= 1) {
				return ItemStack.EMPTY;
			}

			if (data.expansionTimes() < 3) {
				return ItemStack.EMPTY;
			}

			ItemStack result = weapon.copy();
			ForgeData newData = data.withAdvancedExpansion();
			result.set(SaDataComponents.FORGE_DATA.get(), newData);
			updateLore(result, newData);
			return result;
		}

		if (!SaBeadRegistry.isSolidifiedSlab(addition)) {
			BeadInfo bead = SaBeadRegistry.get(addition);
			if (bead == null) {
				return ItemStack.EMPTY;
			}

			if (!isScopeMatch(weapon, bead.scope())) {
				return ItemStack.EMPTY;
			}

			int currentLevel = data.getLevel(bead.attributeId());
			if (currentLevel >= 3) {
				return ItemStack.EMPTY;
			}

			if (!data.solidified().contains(bead.attributeId()) && data.getUsedSlots() >= data.getMaxSlots()) {
				return ItemStack.EMPTY;
			}

			ItemStack result = weapon.copy();
			ForgeData newData = data.withLevel(bead.attributeId(), currentLevel + 1);
			result.set(SaDataComponents.FORGE_DATA.get(), newData);
			updateLore(result, newData);
			return result;
		}

		if (data.attributes().isEmpty()) {
			return ItemStack.EMPTY;
		}

		ItemStack result = weapon.copy();
		ForgeData newData = data.withSolidified();
		result.set(SaDataComponents.FORGE_DATA.get(), newData);
		updateLore(result, newData);
		return result;
	}

	/** 石心在锻造台上提升一级，等级写入物品组件并同步 Lore。 */
	private ItemStack computeStoneHeartResult(ItemStack heart, ItemStack addition) {
		int currentLevel = StoneHeartItem.getLevel(heart);
		if (currentLevel >= StoneHeartData.MAX_LEVEL) {
			return ItemStack.EMPTY;
		}

		int nextLevel = currentLevel + 1;
		if (!isStoneHeartUpgradeMaterial(nextLevel, addition)) {
			return ItemStack.EMPTY;
		}

		ItemStack result = heart.copy();
		result.set(SaDataComponents.STONE_HEART_LEVEL.get(), nextLevel);
		updateStoneHeartLore(result, nextLevel);
		return result;
	}

	private static boolean isStoneHeartUpgradeMaterial(ItemStack stack) {
		return stack.is(SaItems.STONE_ESSENCE_CRYSTAL.get())
			|| stack.is(Items.DIAMOND)
			|| stack.is(Items.NETHERITE_INGOT);
	}

	/** 1 级 4 晶石髓，2 级 3 钻石，3 级 2 下界合金锭。 */
	private static boolean isStoneHeartUpgradeMaterial(int targetLevel, ItemStack stack) {
		return switch (targetLevel) {
			case 1 -> stack.is(SaItems.STONE_ESSENCE_CRYSTAL.get()) && stack.getCount() >= 4;
			case 2 -> stack.is(Items.DIAMOND) && stack.getCount() >= 3;
			case 3 -> stack.is(Items.NETHERITE_INGOT) && stack.getCount() >= 2;
			default -> false;
		};
	}

	private static int stoneHeartUpgradeCost(int targetLevel) {
		return switch (targetLevel) {
			case 1 -> 4;
			case 2 -> 3;
			case 3 -> 2;
			default -> 1;
		};
	}

	private static void updateStoneHeartLore(ItemStack stack, int level) {
		stack.set(
			DataComponents.LORE,
			new ItemLore(List.of(Component.translatable("lore.stoneadventure.stone_heart_level", level)))
		);
	}

	/** 珠子的作用域是否覆盖这把武器。 */
	private boolean isScopeMatch(ItemStack stack, String scope) {
		return switch (scope) {
			case "weapon" -> stack.is(SaTags.ScItems.FORGE_WEAPON_LV4);
			case "hammer" -> stack.is(SaTags.ScItems.FORGE_HAMMER_LV4);
			case "armor" -> stack.is(SaTags.ScItems.FORGE_ARMOR_LV4);
			case "head" -> stack.is(SaTags.ScItems.FORGE_HELMET_LV4);
			case "sword" -> stack.is(SaTags.ScItems.FORGE_SWORD_LV4);
			case "legs" -> stack.is(SaTags.ScItems.FORGE_LEGGINGS_LV4);
			case "feet" -> stack.is(SaTags.ScItems.FORGE_BOOTS_LV4);
			case "chest" -> stack.is(SaTags.ScItems.FORGE_CHESTPLATE_LV4);
			case "sword_and_axe" -> stack.is(SaTags.ScItems.FORGE_SWORD_LV4) || stack.is(SaTags.ScItems.FORGE_AXE_LV4);
			default -> false;
		};
	}

	private void updateLore(ItemStack stack, ForgeData data) {
		List<Component> lore = new ArrayList<>();

		for (Entry<String, String> entry : ATTRIBUTE_NAMES.entrySet()) {
			int level = data.getLevel(entry.getKey());
			if (level > 0) {
				String suffix = data.solidified().contains(entry.getKey()) ? " §8[固化]" : "";
				lore.add(Component.literal(entry.getValue() + " §7Lv." + level + suffix));
			}
		}

		int used = data.getUsedSlots();
		int max = data.getMaxSlots();
		lore.add(Component.literal("§6空位: §7" + used + "/" + max));
		if (data.advancedExpansionTimes() > 0) {
			lore.add(Component.literal("§d§l[高级扩容已开启]"));
		}

		stack.set(DataComponents.LORE, new ItemLore(lore));
	}

	//endregion

	//region 容器交互
	private void consumeInputs() {
		ItemStack base = this.inventory.getStackInSlot(0);
		int cost = 1;
		if (base.is(SaItems.STONE_HEART.get())) {
			cost = stoneHeartUpgradeCost(StoneHeartItem.getLevel(base) + 1);
		}

		ItemStack addition = this.inventory.getStackInSlot(1);
		addition.shrink(cost);
		this.inventory.setStackInSlot(1, addition);
		this.inventory.setStackInSlot(0, ItemStack.EMPTY);
		this.inventory.setStackInSlot(2, ItemStack.EMPTY);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		if (!player.level().isClientSide) {
			this.access.evaluate((level, pos) -> {
				if (level.getBlockEntity(pos) instanceof StoneSmithingTableBlockEntity be) {
					ItemStackHandler inv = be.getInventory();

					for (int i = 0; i < inv.getSlots(); i++) {
						ItemStack stack = inv.getStackInSlot(i);
						if (!stack.isEmpty()) {
							if (!player.getInventory().add(stack)) {
								player.drop(stack, false);
							}

							inv.setStackInSlot(i, ItemStack.EMPTY);
						}
					}
				}

				return true;
			});
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = (Slot)this.slots.get(index);
		if (slot.hasItem()) {
			ItemStack stack = slot.getItem();
			result = stack.copy();
			if (index == 2) {
				if (!moveItemStackTo(stack, 3, 39, true)) {
					return ItemStack.EMPTY;
				}

				slot.onQuickCraft(stack, result);
				if (slot.getItem().isEmpty()) {
					consumeInputs();
				}
			} else if (index < 3) {
				if (!moveItemStackTo(stack, 3, 39, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!moveItemStackTo(stack, 0, 2, false)) {
				return ItemStack.EMPTY;
			}

			if (stack.isEmpty()) {
				slot.set(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
		}

		return result;
	}

	@Override
	public boolean stillValid(Player player) {
		return stillValid(this.access, player, SaBlocks.STONE_SMITHING_TABLE.get());
	}

	//endregion

	//region 属性名与描述文本
	static {
		ATTRIBUTE_NAMES.put("wither", "§0凋零§r");
		ATTRIBUTE_NAMES.put("blindness", "§5失明§r");
		ATTRIBUTE_NAMES.put("regeneration", "§a再生§r");
		ATTRIBUTE_NAMES.put("cleansing", "§b净化§r");
		ATTRIBUTE_NAMES.put("stun", "§8震击§r");
		ATTRIBUTE_NAMES.put("battle_fury", "§c战意§r");
		ATTRIBUTE_NAMES.put("concuss", "§8昏眩§r");
		ATTRIBUTE_NAMES.put("resistance", "§7抗性§r");
		ATTRIBUTE_NAMES.put("health_boost", "§a生机§r");
		ATTRIBUTE_NAMES.put("night_vision", "§9夜视§r");
		ATTRIBUTE_NAMES.put("fire_resistance", "§c抗火§r");
		ATTRIBUTE_NAMES.put("bleeding", "§c失血§r");
		ATTRIBUTE_NAMES.put("combo", "§6连峰§r");
		ATTRIBUTE_NAMES.put("accumulate", "§e积爆§r");
		ATTRIBUTE_NAMES.put("daze", "§8致盲§r");
		ATTRIBUTE_NAMES.put("bulwark", "§7坚壁§r");
		ATTRIBUTE_NAMES.put("speed", "§b迅捷§r");
		ATTRIBUTE_NAMES.put("keen", "§d锐利§r");
		ATTRIBUTE_NAMES.put("execute", "§4处决§r");
		ATTRIBUTE_NAMES.put("sunder", "§4破甲§r");
		ATTRIBUTE_NAMES.put("coagulate_armor", "§7凝甲§r");
		ATTRIBUTE_NAMES.put("dash", "§b迅突§r");
		ATTRIBUTE_NAMES.put("return_blade", "§b回锋§r");
		ATTRIBUTE_NAMES.put("sonic", "§3尖啸§r");
		ATTRIBUTE_NAMES.put("veil", "§3幽暗§r");
		ATTRIBUTE_NAMES.put("petrification", "§8石化§r");
	}
	//endregion
}
