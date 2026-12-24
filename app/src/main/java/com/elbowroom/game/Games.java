package com.elbowroom.game;

import com.elbowroom.game.games.*;
import com.elbowroom.game.school.*;

/** The catalogue of minigames. */
public final class Games {
    private Games() {}

    /** Party games come first, the full-size games after them. */
    public static final int COUNT = 64, ALL = 75;
    /** The learning games start at LEARN. RUSSIAN is the first one about Russian; see {@link #russian}. */
    public static final int LEARN = 75, RUSSIAN = 82, ENGLISH = 111, END = 123;
    /** What each learning game is about. */
    public static final String[] TOPIC = {
            "plus, minus, times", "number pairs", "bigger, smaller, equal", "money and change", "times table", "telling the time", "number rows",
            "жи-ши, ча-ща, чу-щу", "weak vowels and endings", "stress", "spelling words", "parts of speech", "gender of nouns", "ь and ъ", "together or apart",
            "area and perimeter", "division with a rest", "fractions", "order of operations", "written sums", "equations", "hundreds, tens, ones", "word problems", "symmetry", "times table, Roman numbers",
            "root, prefix, suffix, ending", "cases", "silent consonants", "double consonants", "opposites and synonyms", "subject and verb", "tenses of verbs", "words with the same root", "proverbs", "alphabet", "capital letters",
            "words in pictures", "listening", "spelling English words", "words and meanings", "articles", "am, is, are, have, do", "one and many", "in, on, under", "sentences", "colours and numbers", "verbs, past tense", "conversation"};
    private static final int[][] PAGE = {
            {75, 76, 77, 78, 79, 80, 81, 90, 91, 92, 93, 94, 95, 96, 97, 98, 99},
            {82, 83, 84, 85, 86, 87, 88, 89, 100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110},
            {90, 91, 92, 93, 94, 95, 97, 96, 98, 99, 79, 100, 101, 102, 103, 104, 105, 106, 107, 108, 110, 88, 84, 109, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122},
            {111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122}};

    /** The learning games on a page of the School: 0 maths, 1 Russian, 2 the third grade, 3 English. */
    static int[] page(int k) {
        return PAGE[k];
    }

    /** A learning game about Russian. */
    static boolean russian(int id) {
        return id >= RUSSIAN && id < 90 || id >= 100 && id < ENGLISH;
    }

    public static final String[] NAME = {
            "Bumper Blobs",
            "Slime Trails",
            "Lighthouse Leap",
            "Gravity Goons",
            "Tug of Goo",
            "Balloon Bluff",
            "Honk!",
            "Snack Stack",
            "Moo Landing",
            "Tank Tango",
            "Hot Potato",
            "Red Light, Green Goose",
            "Lily Leap",
            "Gone Fishing",
            "Orbit Hoppers",
            "Pogo Painters",
            "Pong Prison",
            "Feed the Beast",
            "Cat and Mice",
            "Magnet Mutts",
            "Tick Tock",
            "Liar Lizard",
            "Pancake Panic",
            "Plinko Pals",
            "Drum Circle",
            "Plank You",
            "Chicken Dive",
            "Dutch Donuts",
            "Stink Tag",
            "Magpie Mayhem",
            "Crumble Floor",
            "Snow Siege",
            "Ninja Heist",
            "Sheep Herd",
            "Sunny Spot",
            "Disco Octopus",
            "Quad Hockey",
            "Penguin Curling",
            "Simon Slime",
            "Odd One Out",
            "Half Baked",
            "Perfect Shape",
            "Spin Cycle",
            "Wobbly Waiter",
            "Burger Rush",
            "Lumber Jam",
            "Shell Shuffle",
            "Croc Dentist",
            "Ink Flood",
            "Fence Farm",
            "Kart-Astrophe",
            "Cannon Kings",
            "Pillow Fight",
            "Rocket Ball",
            "Dragon Boss",
            "Sky Hop",
            "Treasure Dig",
            "Monster Match",
            "Gem Swap",
            "Leaky Pipes",
            "Thumb Archers",
            "Volcano Run",
            "Glass Bridge",
            "Boom Garden",
            "Nightfall",
            "Neon Grand Prix",
            "Black Lab",
            "Zero Zone",
            "Claw Clash",
            "Starfall",
            "Depths", "Deep Dig", "Goal Storm", "Sky Aces", "Tower Siege",
            "Rocket Sums", "Fish Friends", "Hungry Crocodile", "Goose Shop", "Mole Table", "Clockmaker", "Number Train",
            "Letter Road", "Word Bridge", "Stress Drums", "Letter Soup", "Word Balloons", "Three Houses", "Magic Signs", "Glue or Scissors",
            "Garden Plot", "Fair Donuts", "Pizza Parts", "First Step", "Column Sums", "Safe Cracker", "Abacus", "Story Sums", "Mirror Picture", "Memory Pairs",
            "Word Bricks", "Case Lift", "Ghost Letter", "Twin Letters", "Word Threads", "Main Words", "Time Gates", "Root Apples", "Proverb Puzzle", "Book Shelf", "Capital Hunt",
            "Photo Safari", "Echo Parrot", "Letter Hive", "Phone Lines", "A or An", "Grammar Keys", "Two Eggs", "Where Is the Cat?", "Word Train", "Colour Hunt", "Time Machine", "Small Talk"
    };

    /** One sentence that is enough to start playing. */
    public static final String[] RULE = {
            "Hold to wind up, let go to ram. Outlive the others on the ice. Three heats.",
            "Hold to turn. Every press turns the other way. Do not touch slime. Three heats.",
            "Press to jump when the beam sweeps past. Jump late: three close calls mend a heart.",
            "Press to flip gravity. Dodge the spikes on both sides. Five coins make a shield.",
            "Mash to pull the donut home. Press on the glow for triple pull. First to 2.",
            "Hold to inflate, let go to bank it. Biggest balloon that did not pop wins.",
            "Press on HONK! and nothing but HONK! Lies cost a point.",
            "Press to drop each slice. Line them up for the tallest sandwich.",
            "Hold to fire the jetpack. Soft landings score more. Land as often as you can.",
            "Your tank spins by itself. Press to shoot, hold to drive.",
            "Press when the pointer faces a rival to throw the potato. Do not be holding it.",
            "Hold to run. Freeze when the goose looks back.",
            "Press to hop forward from log to log. Every crossing is a point.",
            "Hold to sink the hook, let go to reel in. Gold fish hide deep. Avoid eels.",
            "Press to leap off your planet. Grab stars, bump flyers to steal theirs.",
            "You never stop hopping. Press to turn right. Paint the most tiles; a closed loop fills up.",
            "Your paddle slides by itself. Press to reverse it. Guard your wall.",
            "Hold to aim the distance, let go to throw. Hit the open mouth. Its wish counts double.",
            "Mice: hold to nibble. Cat: press to slam. Everyone gets a turn as the cat.",
            "Hold to switch on your magnet. Pull in bones, not bombs.",
            "Press at the exact second. The clock hides halfway.",
            "Press only when the lizard tells the truth.",
            "Press to flip when it is golden brown. Not raw, not black.",
            "Press to drop a ball. Aim for the 10. The buckets keep moving.",
            "Press when each note hits the ring. Ten in a row doubles your points.",
            "Hold to grow a plank, let go to drop it. Reach the next tower exactly.",
            "Press to open your parachute as LOW as you dare, but above 150 m.",
            "The price keeps falling. Press to buy. Most donuts wins.",
            "Drag to run. If you stink, touch somebody before the cloud bursts.",
            "Drag to fly. Bring treasure to your nest, or rob someone else's.",
            "Drag to run, lift to jump. The floor falls behind you.",
            "Drag to run, lift to throw a snowball. It grows while you run.",
            "You are invisible! Drag, follow your footprints, take gems, avoid the light. Lift for a smoke bomb.",
            "Drag your dog. Sheep run away from it. Push them into your pen. Lift to bark.",
            "Drag to walk, lift to pounce. Be alone in the sunbeam to score.",
            "Drag to dodge. Do not get hit by the bubbles.",
            "Your finger is the mallet. Guard your corner, score in the others.",
            "Drag to aim, lift to slide. Finish close to the middle.",
            "Listen to the slimes, then repeat their song.",
            "One of them is different. Tap it first.",
            "Swipe a line to cut the cookie exactly in half.",
            "Draw the shape in one stroke, as perfectly as you can.",
            "Rub in circles to spin. Follow the arrow, it flips. Full foam counts double.",
            "The plates are toppling! Slide your finger the way they fall to catch them.",
            "Tap the layers on the ticket, from the bottom up.",
            "Tap left or right to chop. Do not stand under a branch.",
            "Watch the acorn, then tap the right cup. Fast answers score more.",
            "Take turns pressing teeth: 1, 2, then 3 points. PASS before it bites.",
            "Take turns. Tap a colour next to your blob to absorb it. Biggest blob wins.",
            "Take turns drawing fences. Close a field to win it and go again.",
            "Hold to steer to the inside, let go to drift out. Five laps. Catch the arrows, avoid the junk.",
            "Hold for power, let go to fire. The barrel swings by itself. Last castle standing wins.",
            "Drag to run, up to jump, lift to swing your pillow. Knock the others out of bed.",
            "Red cars against blue cars. Drag to drive, lift for a rocket boost. First team to 4.",
            "You shoot by yourself. Drag to dodge the fire, lift to jump over the shock wave.",
            "Press to hop onto each crate that slides in. Land in the middle for more.",
            "Drag to search. The redder you glow, the closer the treasure. Lift to dig.",
            "Take turns. Turn over two cards and find pairs. A pair lets you go again.",
            "Swipe to swap two gems. Three in a row pop. Chains score more.",
            "Tap pipes to turn them. Lead the water from the tap to the barrel.",
            "The bow swings by itself. Hold to draw, let go to shoot. Not the bombs!",
            "You climb by yourself. Press to leap to the other wall. Spikes slow you down, lava does not.",
            "Take turns. Tap the upper or the lower pane. One holds, one breaks. Remember the way!",
            "Drag to run, lift to drop a bomb. Then hide! Blow up crates to find presents.",
            "Together against the dark. Survive the waves, find weapons, choose upgrades, beat the bosses.",
            "Eight karts, eight tracks, rockets and turbo. Hold DRIFT in the bends to charge a boost.",
            "First-person duel in an abandoned laboratory. Grab the big guns before the others do.",
            "Sixteen land, one leaves. Loot houses, stay inside the ring, be the last one standing.",
            "Every animal fights in its own way. Knock the others off the stage. Three lives each.",
            "Fly together through five sectors. Power up your ship and take down the giants.",
            "Go down together, room after room. Every animal is a different hero. Collect relics, beat the guardians.",
            "Dig for gems, sell them, buy a better drill, and go deeper than the others dare.",
            "Three against three. HIT passes and shoots, hold it for a storm shot. SLIDE takes the ball away.",
            "Dogfight in the clouds. Pull tight turns, get behind them, and fire.",
            "Hold the gate together. Build towers, upgrade them, and fight beside them.",
            "Tap the right answer. Every one lifts your rocket. First to the Moon!",
            "Tap two fish that make the number on the sign together.",
            "The crocodile eats the bigger side. Tap it, or = if they are the same.",
            "Pay the exact price with coins. A tap on the till takes a coin back.",
            "Hit the mole that holds the right answer before it hides.",
            "Turn the hands: red shows hours, blue shows minutes.",
            "The wagons follow a rule. Find the missing number.",
            "Russian spelling. Tap the side of the road with the right letter.",
            "Russian spelling. Put the missing letter into the bridge.",
            "Russian words. Hit the drum with the stressed syllable.",
            "Russian words. Tap the letters in order and spell the picture.",
            "Russian grammar. Send every word to the right basket: thing, sign or action.",
            "Russian grammar. Drag every word to its house: he, she or it.",
            "Russian spelling. Soft sign, hard sign, or none? Tap a bottle.",
            "Russian spelling. Glue it into one word, or cut it in two?",
            "Drag a plot of the right area or perimeter on the field.",
            "Share the donuts: how many for everybody, and how many are left over?",
            "Tap as many slices as the fraction says, then the green button.",
            "Tap the signs in the order in which the sum is worked out.",
            "Written sums: type the digits from right to left.",
            "Find x, type it in and open the safe.",
            "Push up the beads: hundreds, tens and ones.",
            "Read the story and choose the sum that fits.",
            "Tap the cells that finish the mirror picture.",
            "Turn over two cards: a sum and its answer belong together.",
            "Russian words. Tap the prefix, the root, the suffix or the ending.",
            "Russian grammar. Which case is the red word in? Tap the floor.",
            "Russian spelling. Is there a letter that one cannot hear?",
            "Russian spelling. Is the letter written once or twice?",
            "Russian words. Join the pairs: opposites, words alike, sayings.",
            "Russian grammar. Tap the subject, then the verb of the sentence.",
            "Russian grammar. Past, present or future? Tap the gate.",
            "Russian words. Move the basket and catch words with the same root.",
            "Put the words of a Russian proverb in the right order.",
            "Put the books on the shelf in the order of the Russian alphabet.",
            "Russian spelling. Tap all words that need a capital letter.",
            "What is in the photo? Tap the English word.", "Listen to the parrot and tap what the word means.", "Spell the English word: tap the letters in order.", "Connect every English word with its meaning.", "Which article does the word need? Tap it.", "Tap the word that is missing in the sentence.", "One thing or two? Tap the right spelling for many.", "Where is the cat? Tap the right word.", "Put the words of the English sentence in order.", "Read the words and find the right card.", "Find the English verb, or how it was yesterday.", "Read what the penguin says and tap a fitting reply."
    };

    /** MiniGame.BTN, STICK, PAD or TURN. */
    public static final int[] KIND = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3,
            0, 0, 1, 1, 1, 0, 1, 3, 2, 2, 0, 0, 3, 1,
            4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4,
            2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2,
            2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2,
            2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2
    };

    /** The tune that suits each game. */
    public static final int[] TUNE = {
            Sfx.SNOWDAY, Sfx.SURF, Sfx.GHOST, Sfx.ARCADE, Sfx.TORNADO, Sfx.CANCAN, Sfx.GOOSE, Sfx.LOUNGE, Sfx.ARCADE, Sfx.WESTERN,
            Sfx.MOUNTAIN, Sfx.GOOSE, Sfx.SURF, Sfx.LOUNGE, Sfx.ARCADE, Sfx.DISCO, Sfx.ARCADE, Sfx.BOSS, Sfx.TORNADO, Sfx.SAMBA,
            Sfx.TURKISH, Sfx.CARNIVAL, Sfx.CANCAN, Sfx.SAMBA, Sfx.DISCO, Sfx.WESTERN, Sfx.TORNADO, Sfx.WESTERN, Sfx.CANCAN, Sfx.SAMBA,
            Sfx.BOSS, Sfx.SHCHEDRYK, Sfx.GHOST, Sfx.GOOSE, Sfx.LOUNGE, Sfx.DISCO, Sfx.TURKISH, Sfx.SNOWDAY, Sfx.GHOST, Sfx.KOROBEINIKI,
            Sfx.LOUNGE, Sfx.TURKISH, Sfx.SURF, Sfx.CANCAN, Sfx.SAMBA, Sfx.KOROBEINIKI, Sfx.TURKISH, Sfx.MOUNTAIN, Sfx.SURF, Sfx.KOROBEINIKI,
            Sfx.CANCAN, Sfx.MOUNTAIN, Sfx.LOUNGE, Sfx.TORNADO, Sfx.CROWN, Sfx.SURF, Sfx.WESTERN, Sfx.GHOST, Sfx.ARCADE, Sfx.TURKISH,
            Sfx.WESTERN, Sfx.BOSS, Sfx.GHOST, Sfx.SAMBA, Sfx.NIGHT, Sfx.NEON, Sfx.LAB, Sfx.BOSS, Sfx.DUEL, Sfx.STARS,
            Sfx.CRYPT, Sfx.MINE_CART, Sfx.STADIUM, Sfx.SKY, Sfx.SIEGE, Sfx.STARS, Sfx.SURF, Sfx.SAMBA, Sfx.COUPON, Sfx.MINE_CART,
            Sfx.LOUNGE, Sfx.WESTERN, Sfx.THEME, Sfx.SNOWDAY, Sfx.DISCO, Sfx.CANCAN, Sfx.SKY, Sfx.LOUNGE, Sfx.GHOST, Sfx.TURKISH,
            Sfx.SURF, Sfx.CANCAN, Sfx.SAMBA, Sfx.ARCADE, Sfx.LOUNGE, Sfx.MOUNTAIN, Sfx.GOOSE, Sfx.THEME, Sfx.SNOWDAY, Sfx.TURKISH,
            Sfx.ARCADE, Sfx.LOUNGE, Sfx.GHOST, Sfx.DISCO, Sfx.SNOWDAY, Sfx.THEME, Sfx.STARS, Sfx.MINE_CART, Sfx.KOROBEINIKI, Sfx.LOUNGE,
            Sfx.GOOSE, Sfx.MOUNTAIN, Sfx.FIREFLY, Sfx.GOOSE, Sfx.LOUNGE, Sfx.CANCAN, Sfx.CABLE, Sfx.SNOWDAY, Sfx.GHOST, Sfx.HERO,
            Sfx.SAMBA, Sfx.STARS, Sfx.DISCO,
    };

    /** The two choices before a full-size game. LEVEL decides the first number of a record, STAGE the second. */
    public static final String[] LEVEL_IS = {"DIFFICULTY", "TRACK", "PLACE", "DIFFICULTY", "PLACE", "DIFFICULTY", "DIFFICULTY", "GOAL", "PLACE", "PLACE", "PLACE"},
            STAGE_IS = {"PLACE", "SPEED", "MODE", "MODE", "MODE", "MODE", "WAY IN", "PLANET", "MODE", "MODE", "DIFFICULTY"};
    public static final String[][] LEVEL = {
            {"EASY", "NORMAL", "HARD", "INSANE"},
            {"NEON CITY", "ICE PASS", "LAVA COAST", "SKY RING", "NEON CUP", "JUNGLE RIVER", "DESERT STORM", "CANDY LAND", "MOON BASE", "STAR CUP"},
            {"LAB", "REACTOR", "SEWERS", "FROZEN VAULT", "TEMPLE OF GOLD"},
            {"EASY", "NORMAL", "HARD"},
            {"ROOFTOP", "TEMPLE", "SPACE DOCK", "VOLCANO", "PIRATE SHIP", "ICEBERG"},
            {"EASY", "NORMAL", "HARD"},
            {"EASY", "NORMAL", "HARD"},
            {"1500 COINS", "TO THE CORE", "5 MINUTES"},
            {"STADIUM", "BEACH", "ICE RINK", "STREET"},
            {"ISLANDS", "RED CANYON", "SUNSET CITY"},
            {"MEADOW PASS", "DESERT FORT", "FROZEN BRIDGE"},
    };
    public static final String[][] STAGE = {
            {"FOREST ROAD", "OLD GRAVEYARD", "SNOW VILLAGE"},
            {"CRUISE", "FAST", "TURBO"},
            {"ALL AGAINST ALL", "TWO TEAMS", "GUN GAME"},
            {"ALL AGAINST ALL", "SQUADS"},
            {"3 LIVES", "2 MINUTES", "TWO TEAMS", "SUDDEN DEATH"},
            {"CAMPAIGN", "BOSS RUSH", "SURVIVAL"},
            {"CRYPT", "MUSHROOM CAVES", "FORGE"},
            {"EARTH", "MOON", "FIRE PLANET"},
            {"3 MINUTES", "FIRST TO 5", "GOLDEN GOAL"},
            {"ALL AGAINST ALL", "TWO TEAMS", "BALLOON HUNT"},
            {"EASY", "NORMAL", "HARD"},
    };

    public static MiniGame make(int id) {
        switch (id) {
            case 0: return new BumperBlobs();
            case 1: return new SlimeTrails();
            case 2: return new LighthouseLeap();
            case 3: return new GravityGoons();
            case 4: return new TugOfGoo();
            case 5: return new BalloonBluff();
            case 6: return new Honk();
            case 7: return new SnackStack();
            case 8: return new MooLanding();
            case 9: return new TankTango();
            case 10: return new HotPotato();
            case 11: return new RedLightGoose();
            case 12: return new LilyLeap();
            case 13: return new GoneFishing();
            case 14: return new OrbitHoppers();
            case 15: return new PogoPainters();
            case 16: return new PongPrison();
            case 17: return new FeedTheBeast();
            case 18: return new CatAndMice();
            case 19: return new MagnetMutts();
            case 20: return new TickTock();
            case 21: return new LiarLizard();
            case 22: return new PancakePanic();
            case 23: return new PlinkoPals();
            case 24: return new DrumCircle();
            case 25: return new PlankYou();
            case 26: return new ChickenDive();
            case 27: return new DutchDonuts();
            case 28: return new StinkTag();
            case 29: return new MagpieMayhem();
            case 30: return new CrumbleFloor();
            case 31: return new SnowSiege();
            case 32: return new NinjaHeist();
            case 33: return new SheepHerd();
            case 34: return new SunnySpot();
            case 35: return new DiscoOctopus();
            case 36: return new QuadHockey();
            case 37: return new PenguinCurling();
            case 38: return new SimonSlime();
            case 39: return new OddOneOut();
            case 40: return new HalfBaked();
            case 41: return new PerfectShape();
            case 42: return new SpinCycle();
            case 43: return new WobblyWaiter();
            case 44: return new BurgerRush();
            case 45: return new LumberJam();
            case 46: return new ShellShuffle();
            case 47: return new CrocDentist();
            case 48: return new InkFlood();
            case 49: return new FenceFarm();
            case 50: return new KartAstrophe();
            case 51: return new CannonKings();
            case 52: return new PillowFight();
            case 53: return new RocketBall();
            case 54: return new DragonBoss();
            case 55: return new SkyHop();
            case 56: return new TreasureDig();
            case 57: return new MonsterMatch();
            case 58: return new GemSwap();
            case 59: return new LeakyPipes();
            case 60: return new ThumbArchers();
            case 61: return new VolcanoRun();
            case 62: return new GlassBridge();
            case 63: return new BoomGarden();
            case 64: return new Nightfall();
            case 65: return new NeonGp();
            case 66: return new BlackLab();
            case 67: return new ZeroZone();
            case 68: return new ClawClash();
            case 69: return new Starfall();
            case 70: return new Depths();
            case 71: return new DeepDig();
            case 72: return new GoalStorm();
            case 73: return new SkyAces();
            case 74: return new TowerSiege();
            case 75: return new RocketSums();
            case 76: return new FishPairs();
            case 77: return new HungryCroc();
            case 78: return new GooseShop();
            case 79: return new MoleTable();
            case 80: return new ClockHands();
            case 81: return new NumberTrain();
            case 82: return new LetterRoad();
            case 83: return new WordBridge();
            case 84: return new StressDrum();
            case 85: return new LetterSoup();
            case 86: return new WordBalloons();
            case 87: return new ThreeHouses();
            case 88: return new MagicSign();
            case 89: return new GlueScissors();
            case 90: return new GardenPlot();
            case 91: return new FairDonuts();
            case 92: return new PizzaParts();
            case 93: return new FirstStep();
            case 94: return new ColumnSum();
            case 95: return new SafeCracker();
            case 96: return new Abacus();
            case 97: return new WordTasks();
            case 98: return new MirrorGrid();
            case 99: return new MemoryPairs();
            case 100: return new WordLego();
            case 101: return new CaseLift();
            case 102: return new GhostLetter();
            case 103: return new TwinLetters();
            case 104: return new WordThreads();
            case 105: return new SentenceLines();
            case 106: return new TimeGates();
            case 107: return new RootApples();
            case 108: return new ProverbPuzzle();
            case 109: return new BookShelf();
            case 110: return new CapitalHunt();
            case 111: return new PhotoSafari();
            case 112: return new EchoParrot();
            case 113: return new LetterHive();
            case 114: return new PhoneLines();
            case 115: return new ArticleShop();
            case 116: return new GrammarKeys();
            case 117: return new EggNest();
            case 118: return new WhereCat();
            case 119: return new WordTrain();
            case 120: return new ColourHunt();
            case 121: return new TimeMachine();
            case 122: return new SmallTalk();
            default: throw new IllegalArgumentException("No game " + id);
        }
    }
}
