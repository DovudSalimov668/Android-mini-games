package com.elbowroom.game.school;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Set;

/** Words and sentences for learning English from Russian; four levels each. */
public final class English {
    private English() {}

    /** Marks a text as English that must never be translated by the menus. */
    static String en(String s) {
        return "\u0001" + s;
    }

    /** English word and its translation. */
    static final String[][] WORDS = {
            list("cat=кошка,dog=собака,cow=корова,pig=свинья,duck=утка,fish=рыба,bird=птица,mum=мама,dad=папа,boy=мальчик,girl=девочка,house=дом,door=дверь,book=книга,ball=мяч,toy=игрушка,sun=солнце,tree=дерево,milk=молоко,bread=хлеб,water=вода,apple=яблоко,egg=яйцо,red=красный,blue=синий,green=зелёный,big=большой,small=маленький,one=один,two=два,five=пять,ten=десять"),
            list("sister=сестра,brother=брат,friend=друг,family=семья,school=школа,teacher=учитель,pen=ручка,desk=парта,window=окно,chair=стул,table=стол,horse=лошадь,sheep=овца,mouse=мышь,bear=медведь,cheese=сыр,juice=сок,soup=суп,tea=чай,sugar=сахар,hand=рука,head=голова,nose=нос,eye=глаз,hair=волосы,white=белый,black=чёрный,yellow=жёлтый,happy=счастливый,sad=грустный,seven=семь,twelve=двенадцать"),
            list("morning=утро,evening=вечер,night=ночь,winter=зима,spring=весна,summer=лето,autumn=осень,snow=снег,rain=дождь,wind=ветер,Monday=понедельник,Friday=пятница,Sunday=воскресенье,breakfast=завтрак,dinner=ужин,potato=картофель,carrot=морковь,kitchen=кухня,bedroom=спальня,garden=сад,street=улица,shop=магазин,park=парк,river=река,forest=лес,shirt=рубашка,shoes=туфли,dress=платье,clean=чистый,dirty=грязный,strong=сильный,twenty=двадцать"),
            list("weather=погода,holiday=каникулы,birthday=день рождения,present=подарок,country=страна,city=город,village=деревня,bridge=мост,castle=замок,island=остров,mountain=гора,airport=аэропорт,ticket=билет,suitcase=чемодан,museum=музей,library=библиотека,hospital=больница,doctor=врач,driver=водитель,farmer=фермер,knowledge=знание,question=вопрос,answer=ответ,language=язык,dictionary=словарь,dangerous=опасный,brave=храбрый,clever=умный,tired=усталый,beautiful=красивый,yesterday=вчера,tomorrow=завтра")};

    /** Word and number of its picture in {@link Pic}. */
    static final String[][] PICTURE = {
            list("cat/101,dog/107,cow/36,fish/12,house/0,sun/9,star/7,ball/6,tree/2,book/27,car/29,apple/22,cake/20,key/16"),
            list("moon/8,bear/110,lion/116,frog/111,fox/100,flower/39,lemon/23,banana/38,clock/18,lamp/26,heart/10,ship/30,flag/33,goose/11,cheese/19,drum/31,wolf/106"),
            list("tiger/108,rabbit/109,owl/114,elephant/122,cloud/14,rocket/17,umbrella/25,pencil/35,carrot/24,mushroom/5,crown/13,cherry/34,shark/120,dragon/115,present/32,snowman/28,penguin/113,ice cream/15"),
            list("hedgehog/118,crocodile/119,raccoon/103,watermelon/21,pineapple/37,koala/117,panda/104,unicorn/121,cactus/4,palm tree/3,alien/123,elephant/122,penguin/113,umbrella/25,mushroom/5,snowman/28")};

    /** What follows the article, and the article: a, an, or - for none. */
    static final String[][] ARTICLE = {
            list("cat/a,dog/a,apple/an,egg/an,ball/a,book/a,orange/an,elephant/an,house/a,ant/an,umbrella/an,pen/a,owl/an,tree/a,ice cream/an,frog/a"),
            list("red apple/a,old car/an,big egg/a,orange ball/an,ugly duck/an,new umbrella/a,easy game/an,good idea/a,English book/an,black owl/a,empty box/an,green orange/a,angry dog/an,small elephant/a,interesting film/an,happy ant/a"),
            list("milk/-,dogs/-,apple/an,water/-,books/-,teacher/a,engineer/an,bread/-,eggs/-,old house/an,snow/-,music/-,artist/an,friends/-,yellow umbrella/a,tea/-,doctor/a,island/an"),
            list("hour/an,uniform/a,university/a,honest man/an,useful book/a,umbrella/an,European city/a,advice/-,information/-,homework/-,money/-,unusual day/an,unicorn/a,children/-,hospital/a,hour and a half/an,one-day trip/a,furniture/-")};

    /** Sentence with a gap, right word, wrong words, translation, key of the rule if it is not the right word. */
    static final String[][] GAP = {
            {"I _ a boy.|am|is,are|Я мальчик.", "She _ my mum.|is|am,are|Она моя мама.", "We _ friends.|are|is,am|Мы друзья.", "The cat _ black.|is|are,am|Кошка чёрная.", "They _ big.|are|is,am|Они большие.", "He _ my dad.|is|are,am|Он мой папа.",
                    "You _ my friend.|are|am,is|Ты мой друг.", "I _ happy.|am|are,is|Я счастлив.", "It _ a dog.|is|am,are|Это собака.", "The dogs _ small.|are|is,am|Собаки маленькие.", "I _ seven.|am|is,are|Мне семь лет.", "My ball _ red.|is|am,are|Мой мяч красный.",
                    "Tom and Ann _ here.|are|is,am|Том и Энн здесь.", "I _ not sad.|am|is,are|Мне не грустно."},
            {"I _ a sister.|have|has,am|У меня есть сестра.", "She _ a blue pen.|has|have,is|У неё есть синяя ручка.", "They _ two cats.|have|has,are|У них две кошки.", "He _ a brother.|has|have,is|У него есть брат.", "We _ a big house.|have|has,are|У нас большой дом.",
                    "The dog _ a long nose.|has|have,is|У собаки длинный нос.", "You _ green eyes.|have|has,are|У тебя зелёные глаза.", "Birds _ fly.|can|is,has|Птицы умеют летать.", "I _ swim.|can|am,has|Я умею плавать.", "My friends _ at school.|are|is,have|Мои друзья в школе.",
                    "Ann _ at home.|is|are,has|Энн дома.", "I _ not a teacher.|am|is,have|Я не учитель.", "Fish _ swim.|can|has,are|Рыбы умеют плавать.", "My sister _ black hair.|has|have,is|У моей сестры чёрные волосы."},
            {"_ you like milk?|Do|Does,Are|Ты любишь молоко?", "_ she play chess?|Does|Do,Is|Она играет в шахматы?", "He _ tea every day.|drinks|drink,drinking|Он пьёт чай каждый день.|s", "I _ like soup.|don't|doesn't,am not|Я не люблю суп.", "She _ like fish.|doesn't|don't,isn't|Она не любит рыбу.",
                    "We _ football on Sunday.|play|plays,playing|Мы играем в футбол в воскресенье.|0", "_ they live in London?|Do|Does,Are|Они живут в Лондоне?", "My dad _ in a shop.|works|work,working|Мой папа работает в магазине.|s", "_ your brother swim?|Does|Do,Is|Твой брат плавает?",
                    "They _ go to school on Sunday.|don't|doesn't,aren't|Они не ходят в школу в воскресенье.", "The cat _ fish.|likes|like,liking|Кошка любит рыбу.|s", "I _ up at seven.|get|gets,getting|Я встаю в семь.|0", "There _ a park in our street.|is|are,am|На нашей улице есть парк.|there1", "There _ two books on the desk.|are|is,am|На парте две книги.|there2"},
            {"I _ at home yesterday.|was|were,am|Вчера я был дома.", "They _ in the park yesterday.|were|was,are|Вчера они были в парке.", "_ you see the film yesterday?|Did|Do,Were|Ты вчера смотрел фильм?", "She _ go to school yesterday.|didn't|doesn't,wasn't|Вчера она не ходила в школу.",
                    "I _ help you tomorrow.|will|did,am|Я помогу тебе завтра.", "Look! He _ now.|is running|runs,run|Смотри! Он сейчас бежит.|ing", "They _ TV now.|are watching|watch,watched|Сейчас они смотрят телевизор.|ing", "A horse is _ than a dog.|bigger|big,biggest|Лошадь больше собаки.|er",
                    "It is the _ river in the country.|longest|longer,long|Это самая длинная река в стране.|est", "We _ to London last summer.|went|go,goes|Прошлым летом мы ездили в Лондон.|past", "You _ eat in the library.|mustn't|aren't,wasn't|В библиотеке нельзя есть.", "How _ apples do you want?|many|much,old|Сколько яблок ты хочешь?",
                    "How _ water do you drink?|much|many,old|Сколько воды ты пьёшь?", "We _ tired yesterday.|were|was,are|Вчера мы устали."}};

    /** Why this word: one line for every right answer. */
    static final HashMap<String, String> RULE = new HashMap<String, String>();

    static {
        String[] r = {"am", "«Am» дружит только со словом I: I am.", "is", "He, she, it или кто-то один – говорим is.", "are", "We, you, they или когда много – говорим are.",
                "have", "I, we, you, they – говорим have.", "has", "He, she, it или кто-то один – говорим has.", "can", "Can значит «уметь, мочь» и не меняется.",
                "Do", "Вопрос с I, you, we, they начинаем с Do.", "Does", "Вопрос с he, she, it начинаем с Does.", "don't", "«Не» с I, you, we, they – это don't.", "doesn't", "«Не» с he, she, it – это doesn't.",
                "s", "С he, she, it у глагола появляется -s.", "0", "С I, you, we, they глагол без -s.", "there1", "There is – когда предмет один.", "there2", "There are – когда предметов много.",
                "was", "Прошлое: I, he, she, it – was.", "were", "Прошлое: we, you, they – were.", "Did", "Вопрос о прошлом начинаем с Did.", "didn't", "«Не» в прошлом – это didn't.", "will", "Будущее: will и глагол без изменений.",
                "ing", "Прямо сейчас: am, is, are и глагол с -ing.", "er", "Сравниваем двоих: добавляем -er и слово than.", "est", "«Самый»: the и окончание -est.", "past", "Прошлое время: go превращается в went.", "mustn't", "Mustn't значит «нельзя».",
                "many", "Many – для того, что можно посчитать.", "much", "Much – для того, что не посчитать по штукам."};
        for (int k = 0; k < r.length; k += 2) RULE.put(r[k], r[k + 1]);
    }

    /** One, many, wrong forms, kind of the rule. */
    static final String[][] PLURAL = {
            list2("cat|cats|cates,cat|s,dog|dogs|doges,dog|s,book|books|bookes,book|s,egg|eggs|egges,egg|s,ball|balls|balles,ball|s,duck|ducks|duckes,duck|s,star|stars|stares,star|s,tree|trees|treies,tree|s,apple|apples|applies,apple|s,car|cars|cares,car|s,pen|pens|penes,pen|s,bird|birds|birdes,bird|s"),
            list2("box|boxes|boxs,boxies|es,fox|foxes|foxs,foxies|es,bus|buses|buss,busies|es,dress|dresses|dresss,dressies|es,dish|dishes|dishs,dishies|es,watch|watches|watchs,watchies|es,glass|glasses|glasss,glassies|es,toy|toys|toies,toyes|oy,boy|boys|boies,boyes|oy,house|houses|housies,house|s,horse|horses|horsies,horse|s,bench|benches|benchs,benchies|es"),
            list2("baby|babies|babys,babyes|y,city|cities|citys,cityes|y,story|stories|storys,storyes|y,cherry|cherries|cherrys,cherryes|y,wolf|wolves|wolfs,wolfes|f,leaf|leaves|leafs,leafes|f,knife|knives|knifes,knifs|f,man|men|mans,mens|!,woman|women|womans,womens|!,child|children|childs,childes|!,foot|feet|foots,feets|!,mouse|mice|mouses,mices|!,key|keys|keies,keyes|oy"),
            list2("tooth|teeth|tooths,teeths|!,goose|geese|gooses,geeses|!,sheep|sheep|sheeps,sheepes|=,fish|fish|fishs,fishies|=,deer|deer|deers,deeres|=,person|people|persones,peoples|!,potato|potatoes|potatos,potaties|es,tomato|tomatoes|tomatos,tomaties|es,photo|photos|photoes,photies|o,piano|pianos|pianoes,pianies|o,shelf|shelves|shelfs,shelfes|f,country|countries|countrys,countryes|y,child|children|childs,childrens|!,mouse|mice|mouses,mices|!")};

    static String plural(String kind) {
        return kind.equals("s") ? "Обычно, когда предметов много, добавляем -s." : kind.equals("es") ? "После -s, -x, -ch, -sh и часто после -o добавляем -es." : kind.equals("oy") ? "Перед -y стоит гласная: просто добавляем -s."
                : kind.equals("y") ? "Перед -y согласная: -y меняем на -ies." : kind.equals("f") ? "В этом слове -f или -fe меняем на -ves." : kind.equals("=") ? "Запомни: один и много – слово не меняется." : kind.equals("o") ? "Запомни: в этом слове после -o только -s." : "Слово-исключение. Запомни его!";
    }

    /** Verbs. Levels 0 and 1: verb and translation. Levels 2 and 3: verb, past, wrong forms, translation. */
    static final String[][] VERB = {
            list("run=бегать,jump=прыгать,swim=плавать,eat=есть,sleep=спать,read=читать,write=писать,sing=петь,play=играть,go=идти,see=видеть,like=любить"),
            list("draw=рисовать,dance=танцевать,drink=пить,speak=говорить,listen=слушать,open=открывать,close=закрывать,give=давать,take=брать,make=делать,help=помогать,fly=летать,buy=покупать,wash=мыть,sit=сидеть,stand=стоять"),
            {"play|played|plaied,plaed|играть", "go|went|goed,gone|идти", "see|saw|seed,seen|видеть", "eat|ate|eated,eaten|есть", "run|ran|runned,runed|бегать", "have|had|haved,has|иметь", "do|did|doed,done|делать", "jump|jumped|jumpt,jamp|прыгать",
                    "like|liked|likeed,lake|любить", "come|came|comed,comes|приходить", "drink|drank|drinked,drunk|пить", "swim|swam|swimmed,swum|плавать", "make|made|maked,makes|делать, мастерить", "stop|stopped|stoped,stopt|останавливаться"},
            {"write|wrote|writed,written|писать", "take|took|taked,taken|брать", "give|gave|gived,given|давать", "buy|bought|buyed,brought|покупать", "think|thought|thinked,thinks|думать", "teach|taught|teached,teaches|учить кого-то", "speak|spoke|speaked,spoken|говорить",
                    "fly|flew|flied,flown|летать", "study|studied|studyed,studed|изучать", "find|found|finded,founded|находить", "know|knew|knowed,known|знать", "sleep|slept|sleeped,sleept|спать", "catch|caught|catched,catches|ловить", "break|broke|breaked,broken|ломать", "sing|sang|singed,sung|петь"}};

    /** What somebody says, the fitting reply, two that do not fit, translation of both lines. */
    static final String[][] TALK = {
            {"Hello!|Hi!|Goodbye!,Thank you!|Привет! – Привет!", "What's your name?|My name is Tom.|I'm seven.,It's a cat.|Как тебя зовут? – Меня зовут Том.", "How old are you?|I'm eight.|I'm Ann.,I'm fine.|Сколько тебе лет? – Мне восемь.", "How are you?|I'm fine.|I'm nine.,It's red.|Как дела? – Хорошо.",
                    "Goodbye!|Bye!|Hello!,Yes!|До свидания! – Пока!", "Thank you!|You're welcome!|Hello!,I'm six.|Спасибо! – Пожалуйста!", "What is it?|It's a dog.|I'm a boy.,Bye!|Что это? – Это собака.", "What colour is it?|It's green.|It's a ball.,It's five.|Какого это цвета? – Зелёного."},
            {"Can you swim?|Yes, I can.|Yes, I am.,Yes, it is.|Ты умеешь плавать? – Да, умею.", "Are you a pupil?|Yes, I am.|Yes, I can.,Yes, he is.|Ты ученик? – Да.", "Have you got a cat?|Yes, I have.|Yes, I am.,Yes, it is.|У тебя есть кошка? – Да, есть.", "Where are you from?|I'm from London.|I'm at home.,I'm ten.|Откуда ты? – Я из Лондона.",
                    "Good night!|Good night!|Good morning!,Yes, please.|Спокойной ночи! – Спокойной ночи!", "Would you like some juice?|Yes, please.|Yes, I am.,I'm sorry.|Хочешь сока? – Да, пожалуйста.", "Is it a mouse?|No, it isn't.|No, I'm not.,No, I can't.|Это мышь? – Нет.", "Who is she?|She's my sister.|It's a book.,He's my dad.|Кто она? – Она моя сестра.", "Where is the ball?|It's under the table.|It's red.,It's my ball.|Где мяч? – Он под столом."},
            {"Do you like milk?|Yes, I do.|Yes, I am.,Yes, I can.|Ты любишь молоко? – Да, люблю.", "What time is it?|It's six o'clock.|It's Monday.,It's cold.|Который час? – Шесть часов.", "What day is it today?|It's Friday.|It's summer.,It's ten o'clock.|Какой сегодня день? – Пятница.", "What's the weather like?|It's sunny.|It's Sunday.,It's a tree.|Какая погода? – Солнечно.",
                    "How much is it?|It's two pounds.|It's two o'clock.,There are two.|Сколько это стоит? – Два фунта.", "Does she play tennis?|No, she doesn't.|No, she isn't.,No, I don't.|Она играет в теннис? – Нет, не играет.", "When do you get up?|At seven o'clock.|On the table.,In the park.|Когда ты встаёшь? – В семь часов.", "Happy birthday!|Thank you!|You're welcome.,I'm sorry.|С днём рождения! – Спасибо!", "I'm sorry I'm late.|That's all right.|Happy New Year!,You're welcome.|Извини, что опоздал. – Ничего страшного."},
            {"What are you doing?|I'm reading a book.|I read books.,I'm a doctor.|Что ты делаешь? – Читаю книгу.", "Where did you go yesterday?|I went to the zoo.|I go to the zoo.,I'm in the zoo.|Куда ты ходил вчера? – В зоопарк.", "Shall we go to the park?|Good idea!|Yes, I did.,I went home.|Пойдём в парк? – Хорошая мысль!", "What does your mum do?|She's a teacher.|She's at home.,She's cooking.|Кем работает твоя мама? – Учителем.",
                    "How can I get to the museum?|Go straight on.|It's very old.,At five o'clock.|Как пройти к музею? – Идите прямо.", "Did you like the film?|Yes, I did.|Yes, I do.,Yes, I was.|Тебе понравился фильм? – Да.", "What's the matter?|I have a headache.|I have a brother.,It's Tuesday.|Что случилось? – У меня болит голова.", "Have a nice trip!|Thanks!|Me too, please.,Good evening.|Хорошей поездки! – Спасибо!", "Could you help me, please?|Of course!|Yes, I did.,I'm twelve.|Помоги мне, пожалуйста. – Конечно!"}};

    /** Sentences to put together, with the translation. */
    static final String[][] SENTENCE = {
            {"I am a boy|Я мальчик", "It is a cat|Это кошка", "I see a dog|Я вижу собаку", "She is my mum|Она моя мама", "The ball is red|Мяч красный", "I like milk|Я люблю молоко", "He has a book|У него есть книга", "We are friends|Мы друзья", "The dog is big|Собака большая"},
            {"I can ride a horse|Я умею ездить на лошади", "My sister is seven|Моей сестре семь лет", "The cat is on the chair|Кошка на стуле", "I have two brothers|У меня два брата", "She can not swim|Она не умеет плавать", "Where is my pen|Где моя ручка?", "This is a big house|Это большой дом", "Can you help me|Ты можешь мне помочь?", "We like cheese and bread|Мы любим сыр и хлеб"},
            {"I go to school every day|Я хожу в школу каждый день", "Do you like apple juice|Ты любишь яблочный сок?", "My brother does not drink tea|Мой брат не пьёт чай", "There is a park near my house|Рядом с моим домом есть парк", "It is cold in winter|Зимой холодно", "She reads books in the evening|Она читает книги вечером", "What do you do on Sunday|Что ты делаешь в воскресенье?", "My mum works in a shop|Моя мама работает в магазине"},
            {"We went to the museum yesterday|Мы ходили в музей вчера", "He is playing football now|Он играет в футбол сейчас", "Did you see my new dress|Ты видел моё новое платье?", "I will help you tomorrow|Я помогу тебе завтра", "Winter is colder than autumn|Зима холоднее осени", "How many books do you have|Сколько у тебя книг?", "They did not go to school|Они не ходили в школу", "My room is bigger than yours|Моя комната больше твоей"}};

    static final String[] COLOUR = {"red", "blue", "green", "yellow", "black", "white", "orange", "pink", "brown", "purple"},
            SHAPE = {"star", "heart", "ball", "box"}, SHAPES = {"stars", "hearts", "balls", "boxes"}, NUMBER = {"a", "two", "three", "four", "five", "six", "seven"};

    static final String[] PLACE = {"in", "on", "under", "behind", "next to", "between", "in front of", "above"},
            PLACE_RU = {"в", "на", "под", "за, позади", "рядом с", "между", "перед", "над"};

    static String gap(String e) {
        String[] p = e.split("[|]");
        return p[0].replace("_", p[1]);
    }

    /** Everything that is ever said aloud; the built-in voice has a recording of each. */
    public static Set<String> spoken() {
        Set<String> all = new LinkedHashSet<String>();
        for (String[] l : WORDS) for (String e : l) all.add(e.split("=")[0]);
        for (String[] l : PICTURE) for (String e : l) all.add(e.split("/")[0]);
        for (String[] l : ARTICLE) for (String e : l) all.add(article(e));
        for (String[] l : GAP) for (String e : l) all.add(gap(e));
        for (String[] l : PLURAL) for (String e : l) all.add(e.split("[|]")[1]);
        for (int l = 0; l < 4; l++) for (String e : VERB[l]) all.add(l < 2 ? e.split("=")[0] : e.split("[|]")[1]);
        for (String[] l : TALK) for (String e : l) for (int k = 0; k < 2; k++) all.add(e.split("[|]")[k]);
        for (String[] l : SENTENCE) for (String e : l) all.add(e.split("[|]")[0]);
        for (int k = 0; k < PLACE.length; k++) all.add(place(k));
        for (String[] l : new String[][]{COLOUR, SHAPE, SHAPES, NUMBER, {"big", "small", "and"}}) for (String e : l) all.add(e);
        return all;
    }

    static String article(String e) {
        String[] p = e.split("/");
        return p[1].equals("-") ? p[0] : p[1] + " " + p[0];
    }

    static String place(int k) {
        return "The cat is " + PLACE[k] + (k == 5 ? " the boxes." : " the box.");
    }

    private static String[] list(String s) {
        return s.split(",");
    }

    /** Entries of four parts whose third part has a comma of its own. */
    private static String[] list2(String s) {
        String[] p = s.split(",");
        String[] r = new String[p.length / 2];
        for (int k = 0; k < r.length; k++) r[k] = p[k * 2] + "," + p[k * 2 + 1];
        return r;
    }
}
