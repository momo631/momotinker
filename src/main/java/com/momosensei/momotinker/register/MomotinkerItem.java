package com.momosensei.momotinker.register;

import com.momosensei.momotinker.Items.block.*;
import com.momosensei.momotinker.Items.ingot.*;
import com.momosensei.momotinker.Items.other.*;
import com.momosensei.momotinker.Items.pull_entity;
import com.momosensei.momotinker.Items.tool.gungnir.gungnir_disabled_item;
import com.momosensei.momotinker.Items.tool.revelation_fruit;
import com.momosensei.momotinker.Items.tool.star_seeking_pointer;
import com.momosensei.momotinker.Items.tool.twilight_ego;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.momosensei.momotinker.Momotinker.MOD_ID;


public class MomotinkerItem {
    public MomotinkerItem() {
    }
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    public static final RegistryObject<Item> laomo = ITEMS.register("laomo", () -> new Item(MomotinkerTables.material()));
    public static final RegistryObject<Item> interdimensional_crystal = ITEMS.register("interdimensional_crystal", () -> new interdimensional_crystal(MomotinkerTables.material()));
    public static final RegistryObject<Item> arriving_at_the_other_shore = ITEMS.register("arriving_at_the_other_shore", () -> new arriving_at_the_other_shore(MomotinkerTables.material()));
    public static final RegistryObject<Item> spirit_visage = ITEMS.register("spirit_visage", () -> new spirit_visage(MomotinkerTables.material()));
    public static final RegistryObject<Item> heartsteel = ITEMS.register("heartsteel", () -> new heartsteel(MomotinkerTables.material()));

    public static final RegistryObject<Item> gluttony_core = ITEMS.register("gluttony_core", () -> new gluttony_core(MomotinkerTables.material()));
    public static final RegistryObject<Item> greedy_contract = ITEMS.register("greedy_contract", () -> new greedy_contract(MomotinkerTables.material()));
    public static final RegistryObject<Item> lust_mirror = ITEMS.register("lust_mirror", () -> new lust_mirror(MomotinkerTables.material()));
    public static final RegistryObject<Item> arrogance_proof = ITEMS.register("arrogance_proof", () -> new arrogance_proof(MomotinkerTables.material()));
    public static final RegistryObject<Item> rage_stone_statue = ITEMS.register("rage_stone_statue", () -> new rage_stone_statue(MomotinkerTables.material()));
    public static final RegistryObject<Item> lazy_grail = ITEMS.register("lazy_grail", () -> new lazy_grail(MomotinkerTables.material()));
    public static final RegistryObject<Item> jealous_notes = ITEMS.register("jealous_notes", () -> new jealous_notes(MomotinkerTables.material()));
    public static final RegistryObject<Item> compassion_mask = ITEMS.register("compassion_mask", () -> new compassion_mask(MomotinkerTables.material()));

    public static final RegistryObject<Item> dim_dark_gold = ITEMS.register("dim_dark_gold", () -> new dim_dark_gold(MomotinkerTables.material()));
    public static final RegistryObject<Item> stained_blood_gold = ITEMS.register("stained_blood_gold", () -> new stained_blood_gold(MomotinkerTables.material()));
    public static final RegistryObject<Item> starry_mysterious_gold = ITEMS.register("starry_mysterious_gold", () -> new starry_mysterious_gold(MomotinkerTables.material()));
    public static final RegistryObject<Item> devouring_demon_gold = ITEMS.register("devouring_demon_gold", () -> new devouring_demon_gold(MomotinkerTables.material()));
    public static final RegistryObject<Item> nihilism = ITEMS.register("nihilism", () -> new nihilism(MomotinkerTables.material()));
    public static final RegistryObject<Item> meteor_nucleus = ITEMS.register("meteor_nucleus", () -> new meteor_nucleus(MomotinkerTables.material()));
    public static final RegistryObject<Item> ashen_platinum = ITEMS.register("ashen_platinum", () -> new ashen_platinum(MomotinkerTables.material()));
    public static final RegistryObject<Item> hadal_platinum = ITEMS.register("hadal_platinum", () -> new hadal_platinum(MomotinkerTables.material()));
    public static final RegistryObject<Item> stellar_core_platinum = ITEMS.register("stellar_core_platinum", () -> new stellar_core_platinum(MomotinkerTables.material()));
    public static final RegistryObject<Item> crystallized_platinum = ITEMS.register("crystallized_platinum", () -> new crystallized_platinum(MomotinkerTables.material()));
    public static final RegistryObject<Item> living_platinum = ITEMS.register("living_platinum", () -> new living_platinum(MomotinkerTables.material()));
    public static final RegistryObject<Item> twilight_purple_gold = ITEMS.register("twilight_purple_gold", () -> new twilight_purple_gold(MomotinkerTables.material()));
    public static final RegistryObject<Item> timetrace_purple_gold = ITEMS.register("timetrace_purple_gold", () -> new timetrace_purple_gold(MomotinkerTables.material()));
    public static final RegistryObject<Item> reversetime_purple_gold = ITEMS.register("reversetime_purple_gold", () -> new reversetime_purple_gold(MomotinkerTables.material()));
    public static final RegistryObject<Item> core_of_felony = ITEMS.register("core_of_felony", () -> new core_of_felony(MomotinkerTables.material()));
    public static final RegistryObject<Item> rhythm_slime = ITEMS.register("rhythm_slime", () -> new rhythm_slime(MomotinkerTables.material()));
    public static final RegistryObject<Item> dragon_jade = ITEMS.register("dragon_jade", () -> new dragon_jade(MomotinkerTables.material()));

    public static final RegistryObject<Item> immortal_weiqi = ITEMS.register("immortal_weiqi", () -> new immortal_weiqi(MomotinkerTables.material()));
    public static final RegistryObject<Item> mountain_river_paintings = ITEMS.register("mountain_river_paintings", () -> new mountain_river_paintings(MomotinkerTables.material()));

    public static final RegistryObject<Item> three_dollar_bill = ITEMS.register("three_dollar_bill", () -> new three_dollar_bill(MomotinkerTables.material()));

    public static final RegistryObject<Item> dragon_mithril = ITEMS.register("dragon_mithril", () -> new dragon_mithril(MomotinkerTables.material()));
    public static final RegistryObject<Item> raw_dragon_mithril = ITEMS.register("raw_dragon_mithril", () -> new raw_dragon_mithril(MomotinkerTables.material()));
    public static final RegistryObject<Item> titan_steel = ITEMS.register("titan_steel", () -> new titan_steel(MomotinkerTables.material()));
    public static final RegistryObject<Item> raw_titan_steel = ITEMS.register("raw_titan_steel", () -> new raw_titan_steel(MomotinkerTables.material()));

    public static final RegistryObject<Item> spear_entity = ITEMS.register("spear_entity", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> cleanse_item = ITEMS.register("cleanse_item",()-> new Item(new Item.Properties()));
    public static final RegistryObject<Item> twilight_ego = ITEMS.register("twilight_ego", () -> new twilight_ego(MomotinkerTables.material()));
    public static final RegistryObject<Item> pull_entity = ITEMS.register("pull_entity", () -> new pull_entity(new Item.Properties()));

    public static final RegistryObject<Item> star_seeking_pointer = ITEMS.register("star_seeking_pointer", () -> new star_seeking_pointer(MomotinkerTables.material()));
    public static final RegistryObject<Item> revelation_fruit = ITEMS.register("revelation_fruit", () -> new revelation_fruit(MomotinkerTables.material()));
    public static final RegistryObject<Item> gungnir_disabled_item = ITEMS.register("gungnir_disabled_item", () -> new gungnir_disabled_item(new Item.Properties()));
    public static final RegistryObject<Item> scorching_fragments = ITEMS.register("scorching_fragments", () -> new scorching_fragments(MomotinkerTables.material()));

    public static final RegistryObject<Item> hidden_bit_a = ITEMS.register("hidden_bit_a", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> hidden_bit_b = ITEMS.register("hidden_bit_b", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> hidden_bit_c = ITEMS.register("hidden_bit_c", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> hidden_bit_d = ITEMS.register("hidden_bit_d", ()->new Item(new Item.Properties()));
    public static final RegistryObject<Item> hidden_bit_e = ITEMS.register("hidden_bit_e", ()->new Item(new Item.Properties()));


    public static final RegistryObject<BlockItem> Laomo_block = ITEMS.register("laomo_block", () -> new BlockItem(MomotinkerBlock.Laomo_block.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> dimensional_prism = ITEMS.register("dimensional_prism", () -> new dimensional_prism(MomotinkerBlock.dimensional_prism.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> meteor_nucleus_block = ITEMS.register("meteor_nucleus_block", () -> new meteor_nucleus_block(MomotinkerBlock.meteor_nucleus_block.get(), new Item.Properties()));

    public static final RegistryObject<Item> jujube_wood_sapling = ITEMS.register("jujube_wood_sapling", () -> new BlockItem(MomotinkerBlock.jujube_wood_sapling.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> jujube_wood_log = ITEMS.register("jujube_wood_log", () -> new BlockItem(MomotinkerBlock.jujube_wood_log.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> jujube_wood_leaves = ITEMS.register("jujube_wood_leaves", () -> new BlockItem(MomotinkerBlock.jujube_wood_leaves.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> jujube_wood_planks = ITEMS.register("jujube_wood_planks", () -> new BlockItem(MomotinkerBlock.jujube_wood_planks.get(), new Item.Properties()));

    public static final RegistryObject<BlockItem> lightning_strike_wood = ITEMS.register("lightning_strike_wood", () -> new lightning_strike_wood(MomotinkerBlock.lightning_strike_wood.get(), new Item.Properties()));

    public static final RegistryObject<BlockItem> fruit_cake = ITEMS.register("fruit_cake", () -> new BlockItem(MomotinkerBlock.fruit_cake.get(), new Item.Properties().stacksTo(16)));

    public static final RegistryObject<BlockItem> dragon_mithril_ore = ITEMS.register("dragon_mithril_ore", () -> new dragon_mithril_ore(MomotinkerBlock.dragon_mithril_ore.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> titan_steel_ore = ITEMS.register("titan_steel_ore", () -> new titan_steel_ore(MomotinkerBlock.titan_steel_ore.get(), new Item.Properties()));

//    public static final RegistryObject<BlockItem> special_tinker = ITEMS.register("special_tinker_station", () ->  new BlockItem(MomotinkerBlock.special_tinker.get(),new Item.Properties()));


}