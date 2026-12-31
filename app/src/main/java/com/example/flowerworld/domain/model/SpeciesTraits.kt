package com.example.flowerworld.domain.model

/** A trait written in the bundled plant guide as a short [code]. */
interface CodedTrait {
    val code: String
}

/** What a species grows in. */
enum class SoilMix(override val code: String) : CodedTrait {
    Loam("loam"),
    Potting("potting"),
    SandyLoam("sandyloam"),
    Humus("humus"),
    Cactus("cactus"),
    Airy("airy"),
    AcidMix("acid"),
    Epiphyte("epiphyte"),
    Bark("bark"),
    Carnivorous("carniv"),
    Sand("sand"),
    Fern("fern"),
    Mount("mount"),
    Violet("violet"),
    Water("water"),
    Bonsai("bonsai"),
    Clay("clay"),
    Jar("jar"),
    Tray("tray"),
    Moss("moss"),
    Rock("rock"),
    Aquarium("aqua"),
    Pond("pond"),
    Bog("bog"),
    None("none"),
}

/** How to tell that it is time to water. */
enum class WateringRule(override val code: String) : CodedTrait {
    FullyDry("fully"),
    MostlyDry("mostly"),
    Top5Cm("top5"),
    Top3Cm("top3"),
    SurfaceDry("surface"),
    EvenlyMoist("moist"),
    AlwaysWet("wet"),
    InWater("aquatic"),
    Soak("soak"),
    WeeklyRain("week25"),
    DroughtOnly("drought"),
    Rinse("rinse"),
    Flood("flood"),
    LeafCup("cup"),
    BarkAlmostDry("bark"),
    ChangeWater("change"),
    NotNeeded("none"),
}

/** How much light a species wants. */
enum class LightLevel(override val code: String) : CodedTrait {
    Low("low"),
    Medium("medium"),
    Bright("bright"),
    Any("any"),
    FullSun("sun"),
    SunOrPartShade("sun_part"),
    PartShade("part"),
    Shade("shade"),
}

/** Where a species is grown. */
enum class GrowingPlace(override val code: String) : CodedTrait {
    Pot("pot"),
    OpenGround("bed"),
    Jar("jar"),
    Tray("tray"),
    Aquarium("aquarium"),
    Pond("pond"),
    Vase("vase"),
    Mounted("mount"),
    None("none"),
}

/** What kind of pot suits a species. */
enum class PotStyle(override val code: String) : CodedTrait {
    Snug("snug"),
    OneSizeUp("up1"),
    Heavy("heavy"),
    Container("cont"),
    Shallow("shallow"),
    OrMounted("mount"),
    Hanging("hang"),
    Deep("deep"),
    Vase("vase"),
    Basket("basket"),
}

/** What to feed a species with. */
enum class FertilizerType(override val code: String) : CodedTrait {
    Balanced("bal"),
    BalancedHalf("bal_half"),
    BalancedQuarter("bal_quarter"),
    Cactus("cactus"),
    Bloom("bloom"),
    Palm("palm"),
    Violet("violet"),
    Bromeliad("brom"),
    Orchid("orchid"),
    AcidLoving("acid"),
    HighPotassium("highK"),
    SlowRelease("slow"),
    AnyComplete("any"),
    Citrus("citrus"),
    Rose("rose"),
    LowNitrogen("lowN"),
    HighNitrogen("highN"),
    Lawn("lawn"),
    Compost("compost"),
    None("none"),
    Bulb("bulb"),
    RootTabs("tabs"),
    AquariumLiquid("aqua"),
    Insects("insects"),
}

/** What to cut. */
enum class PruningKind(override val code: String) : CodedTrait {
    SpentFlowers("spent"),
    DeadParts("dead"),
    Shape("shape"),
    Pinch("pinch"),
    Hard("hard"),
    None("none"),
    Roots("root"),
    Thin("thin"),
    Suckers("suckers"),
    FruitWood("fruitwood"),
    ToGround("ground"),
    Mow("mow"),
    Harvest("harvest"),
    OldWood("oldwood"),
    Train("train"),
    Runners("runners"),
}

/** What is done with the roots, or how a plant that is not repotted gets into its place. */
enum class RepottingKind(override val code: String) : CodedTrait {
    Repot("repot"),
    Divide("divide"),
    Lift("lift"),
    PlantOnce("plant"),
    Offsets("offsets"),
    None("none"),
    Annual("annual"),
    Sow("sow"),
}

/** What to mind when repotting. */
enum class RepottingNote(override val code: String) : CodedTrait {
    LiftForWinter("lift"),
    SeparateOffsets("offsets"),
    AfterBloom("after_bloom"),
    Dormant("dormant"),
    DislikesMoving("dislikes"),
    AfterFrost("after_frost"),
}

/** How harmful a species is. [NotListed]: only one source, and it mentions no harm; too little to call the plant safe. From the least to the most harmful. */
enum class ToxicityLevel(override val code: String) : CodedTrait {
    Safe("safe"),
    NotListed("not_listed"),
    Mild("mild"),
    Toxic("toxic"),
    Dangerous("dangerous"),
}

/** Animals a species is reported to harm. */
enum class Pet(override val code: String) : CodedTrait {
    Cats("cats"),
    Dogs("dogs"),
    Horses("horses"),
}

/** What makes a species harmful. */
enum class ToxicCause(override val code: String) : CodedTrait {
    Oxalates("oxalates"),
    Terpenes("terpenes"),
    Saponins("saponins"),
    Cycasin("cycasin"),
    Alkaloids("alkaloids"),
    Cyanide("cyanide"),
    Glycosides("glycosides"),
    CardiacGlycosides("cardiac"),
    Aloin("aloin"),
    Lycorine("lycorine"),
    Phototoxins("photo"),
    Toxalbumins("toxalbumin"),
    EssentialOils("oils"),
    Thujone("thujone"),
    Grayanotoxins("grayanotoxin"),
    Taxine("taxine"),
    Tulipalin("tulipalin"),
    Lectins("lectins"),
    Solanine("solanine"),
    AlliumSulfides("allium"),
    Nicotine("nicotine"),
    Caffeine("caffeine"),
}

/** How hard a species is to grow. */
enum class Difficulty(override val code: String) : CodedTrait {
    Easy("easy"),
    Medium("medium"),
    Hard("hard"),
}

/** Diseases and disorders of plants. */
enum class Disease(override val code: String) : CodedTrait {
    RootRot("rootrot"),
    LeafSpot("leafspot"),
    PowderyMildew("pmildew"),
    Botrytis("botrytis"),
    Nematodes("nemat"),
    StemRot("stemrot"),
    SouthernBlight("southern"),
    Fusarium("fusarium"),
    BacterialSpot("bactspot"),
    Mold("mould"),
    BrownPatch("brownpatch"),
    SootyMold("sooty"),
    Rust("rust"),
    BulbRot("bulbrot"),
    Chlorosis("chlorosis"),
    SoftRot("softrot"),
    Virus("virus"),
    Anthracnose("anthrac"),
    CrownRot("crownrot"),
    Yellows("yellows"),
    Phytophthora("phytoph"),
    Smut("smut"),
    PinkRot("pinkrot"),
    LeafScorch("scorch"),
    Scab("scab"),
    Canker("canker"),
    BlackRot("blackrot"),
    LeafCurl("curl"),
    BacterialWilt("bactwilt"),
    DownyMildew("dmildew"),
    HoneyFungus("honeyfungus"),
    RingSpot("ringspot"),
    Aspergillus("aspergillus"),
    NeedleCast("needle"),
    TipBlight("tipblight"),
    Verticillium("vertic"),
    DutchElm("dutch"),
    FireBlight("fireblight"),
    BrownRot("brownrot"),
    TarSpot("tarspot"),
    OakWilt("oakwilt"),
    BoxBlight("boxblight"),
    PetalBlight("petal"),
    Gall("gall"),
    BlackSpot("blackspot"),
    Clubroot("clubroot"),
    LeafBlight("leafblight"),
    DampingOff("damping"),
    RedBlotch("redblotch"),
    WhiteMold("whitemold"),
    ClematisWilt("clemwilt"),
    DollarSpot("dollarspot"),
    RedThread("redthread"),
    SnowMold("snowmold"),
    BlossomEndRot("endrot"),
    Blackleg("blackleg"),
    EarlyBlight("earlyblight"),
    LateBlight("lateblight"),
    CommonScab("commonscab"),
    MummyBerry("mummy"),
    BlackKnot("blackknot"),
    NoneSerious("noserious"),
    CitrusGreening("greening"),
    ChestnutBlight("chestblight"),
    RiceBlast("blast"),
    FoodPathogens("pathogens"),
    Pollution("pollution"),

    // pests: not in the plant guide data, only a plant in the hospital can have them
    SpiderMites("spidermites"),
    Aphids("aphids"),
    Mealybugs("mealybugs"),
    ScaleInsects("scale"),
    Thrips("thrips"),
    Whiteflies("whiteflies"),
    FungusGnats("fungusgnats"),

    /** The user sees that the plant is sick but does not know why. */
    Unknown("unknown"),
}

/** Rough kinds of plants the catalog can be narrowed by. */
enum class SpeciesGroup(override val code: String) : CodedTrait {
    Foliage("foliage"),
    Succulents("succulents"),
    Flowering("flowering"),
    Edible("edible"),
    Garden("garden"),
    Special("special"),
}

/** Whether and when a species flowers. */
enum class FloweringKind(override val code: String) : CodedTrait {
    InMonths("months"),
    Rare("rare"),
    Never("none"),
    OnceInLife("once"),
}

/** The reaction of the soil a species accepts. */
enum class SoilAcidity(override val code: String) : CodedTrait {
    Acid("acid"),
    Neutral("neutral"),
    Alkaline("alkaline"),
}
