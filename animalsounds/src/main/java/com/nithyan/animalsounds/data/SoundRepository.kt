package com.nithyan.animalsounds.data

import com.nithyan.animalsounds.R

/**
 * Repository providing predefined sound items across all categories,
 * sorted strictly in alphabetical order (A-Z).
 *
 * HOW TO ADD CUSTOM AUDIO & IMAGES:
 * 1. Place raw audio files (.mp3, .wav, or .ogg) into `app/src/main/res/raw/`
 *    (e.g., `res/raw/my_custom_lion.mp3`).
 * 2. Place vector or raster images into `app/src/main/res/drawable/`
 *    (e.g., `res/drawable/ic_custom_lion.png`).
 * 3. Reference them in the items list below using `R.raw.my_custom_lion`
 *    and `R.drawable.ic_custom_lion`.
 */
object SoundRepository {

    val allSounds: List<SoundItem> = listOf(
        // ==================== FARM CATEGORY (A-Z) ====================
        SoundItem(
            id = "farm_alpaca",
            name = "Alpaca",
            soundText = "Mmm-hum!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_sheep,
            soundRes = R.raw.alpaca,
            emoji = "🦙"
        ),
        SoundItem(
            id = "farm_bee",
            name = "Bee",
            soundText = "Bzz-bzz!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_duck,
            soundRes = R.raw.bee,
            emoji = "🐝"
        ),
        SoundItem(
            id = "farm_bull",
            name = "Bull",
            soundText = "Moo-grrr!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_cow,
            soundRes = R.raw.bull,
            emoji = "🐂"
        ),
        SoundItem(
            id = "farm_cat",
            name = "Cat",
            soundText = "Meow!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_cat,
            soundRes = R.raw.cat,
            emoji = "🐱"
        ),
        SoundItem(
            id = "farm_chick",
            name = "Chick",
            soundText = "Cheep!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_duck,
            soundRes = R.raw.chick,
            emoji = "🐣"
        ),
        SoundItem(
            id = "farm_chicken",
            name = "Chicken",
            soundText = "Cluck!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_rooster,
            soundRes = R.raw.chicken,
            emoji = "🐔"
        ),
        SoundItem(
            id = "farm_cow",
            name = "Cow",
            soundText = "Moo!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_cow,
            soundRes = R.raw.cow,
            emoji = "🐮"
        ),
        SoundItem(
            id = "farm_dog",
            name = "Dog",
            soundText = "Woof!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_dog,
            soundRes = R.raw.dog,
            emoji = "🐶"
        ),
        SoundItem(
            id = "farm_donkey",
            name = "Donkey",
            soundText = "Hee-haw!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_horse,
            soundRes = R.raw.donkey,
            emoji = "🫏"
        ),
        SoundItem(
            id = "farm_duck",
            name = "Duck",
            soundText = "Quack!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_duck,
            soundRes = R.raw.duck,
            emoji = "🦆"
        ),
        SoundItem(
            id = "farm_goat",
            name = "Goat",
            soundText = "Bleat!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_cow,
            soundRes = R.raw.goat,
            emoji = "🐐"
        ),
        SoundItem(
            id = "farm_goose",
            name = "Goose",
            soundText = "Honk-honk!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_duck,
            soundRes = R.raw.goose,
            emoji = "🪿"
        ),
        SoundItem(
            id = "farm_guinea_pig",
            name = "Guinea Pig",
            soundText = "Wheek-wheek!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_pig,
            soundRes = R.raw.guinea_pig,
            emoji = "🐹"
        ),
        SoundItem(
            id = "farm_hamster",
            name = "Hamster",
            soundText = "Squeak-squeak!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_pig,
            soundRes = R.raw.hamster,
            emoji = "🐹"
        ),
        SoundItem(
            id = "farm_horse",
            name = "Horse",
            soundText = "Neigh!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_horse,
            soundRes = R.raw.horse,
            emoji = "🐴"
        ),
        SoundItem(
            id = "farm_mouse",
            name = "Mouse",
            soundText = "Squeak!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_cat,
            soundRes = R.raw.mouse,
            emoji = "🐭"
        ),
        SoundItem(
            id = "farm_pig",
            name = "Pig",
            soundText = "Oink!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_pig,
            soundRes = R.raw.pig,
            emoji = "🐷"
        ),
        SoundItem(
            id = "farm_rabbit",
            name = "Rabbit",
            soundText = "Thump-thump!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_cat,
            soundRes = R.raw.rabbit,
            emoji = "🐰"
        ),
        SoundItem(
            id = "farm_rooster",
            name = "Rooster",
            soundText = "Cock-a-doodle-doo!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_rooster,
            soundRes = R.raw.rooster,
            emoji = "🐓"
        ),
        SoundItem(
            id = "farm_sheep",
            name = "Sheep",
            soundText = "Baa!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_sheep,
            soundRes = R.raw.sheep,
            emoji = "🐑"
        ),
        SoundItem(
            id = "farm_turkey",
            name = "Turkey",
            soundText = "Gobble!",
            category = SoundCategory.FARM,
            imageRes = R.drawable.ic_rooster,
            soundRes = R.raw.turkey,
            emoji = "🦃"
        ),

        // ==================== WILD CATEGORY (A-Z) ====================
        SoundItem(
            id = "wild_alligator",
            name = "Alligator",
            soundText = "Chomp-grunt!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_snake,
            soundRes = R.raw.alligator,
            emoji = "🐊"
        ),
        SoundItem(
            id = "wild_bear",
            name = "Bear",
            soundText = "Grrr!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_bear,
            soundRes = R.raw.bear,
            emoji = "🐻"
        ),
        SoundItem(
            id = "wild_camel",
            name = "Camel",
            soundText = "Grunt!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_horse,
            soundRes = R.raw.camel,
            emoji = "🐫"
        ),
        SoundItem(
            id = "wild_cheetah",
            name = "Cheetah",
            soundText = "Purr-growl!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_lion,
            soundRes = R.raw.cheetah,
            emoji = "🐆"
        ),
        SoundItem(
            id = "wild_chimpanzee",
            name = "Chimpanzee",
            soundText = "Ooh-ooh-ee!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_monkey,
            soundRes = R.raw.chimpanzee,
            emoji = "🐒"
        ),
        SoundItem(
            id = "wild_deer",
            name = "Deer",
            soundText = "Bark-bellow!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_horse,
            soundRes = R.raw.deer,
            emoji = "🦌"
        ),
        SoundItem(
            id = "wild_elephant",
            name = "Elephant",
            soundText = "Trumpet!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_elephant,
            soundRes = R.raw.elephant,
            emoji = "🐘"
        ),
        SoundItem(
            id = "wild_fox",
            name = "Fox",
            soundText = "Yip-yap!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_dog,
            soundRes = R.raw.fox,
            emoji = "🦊"
        ),
        SoundItem(
            id = "wild_frog",
            name = "Frog",
            soundText = "Ribbit!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_frog,
            soundRes = R.raw.frog,
            emoji = "🐸"
        ),
        SoundItem(
            id = "wild_giraffe",
            name = "Giraffe",
            soundText = "Hum!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_horse,
            soundRes = R.raw.giraffe,
            emoji = "🦒"
        ),
        SoundItem(
            id = "wild_gorilla",
            name = "Gorilla",
            soundText = "Grunt!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_monkey,
            soundRes = R.raw.gorilla,
            emoji = "🦍"
        ),
        SoundItem(
            id = "wild_hippo",
            name = "Hippo",
            soundText = "Grunt-snort!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_elephant,
            soundRes = R.raw.hippo,
            emoji = "🦛"
        ),
        SoundItem(
            id = "wild_hyena",
            name = "Hyena",
            soundText = "Ha-ha-whoop!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_dog,
            soundRes = R.raw.hyena,
            emoji = "🐾"
        ),
        SoundItem(
            id = "wild_kangaroo",
            name = "Kangaroo",
            soundText = "Chuff!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_bear,
            soundRes = R.raw.kangaroo,
            emoji = "🦘"
        ),
        SoundItem(
            id = "wild_koala",
            name = "Koala",
            soundText = "Bellow!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_bear,
            soundRes = R.raw.koala,
            emoji = "🐨"
        ),
        SoundItem(
            id = "wild_leopard",
            name = "Leopard",
            soundText = "Growl!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_lion,
            soundRes = R.raw.leopard,
            emoji = "🐆"
        ),
        SoundItem(
            id = "wild_lion",
            name = "Lion",
            soundText = "Roar!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_lion,
            soundRes = R.raw.lion,
            emoji = "🦁"
        ),
        SoundItem(
            id = "wild_monkey",
            name = "Monkey",
            soundText = "Ooh-ooh-ah-ah!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_monkey,
            soundRes = R.raw.monkey,
            emoji = "🐒"
        ),
        SoundItem(
            id = "wild_panda",
            name = "Panda",
            soundText = "Bleat-squeak!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_bear,
            soundRes = R.raw.panda,
            emoji = "🐼"
        ),
        SoundItem(
            id = "wild_rhino",
            name = "Rhino",
            soundText = "Snort!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_elephant,
            soundRes = R.raw.rhino,
            emoji = "🦏"
        ),
        SoundItem(
            id = "wild_snake",
            name = "Snake",
            soundText = "Hissss!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_snake,
            soundRes = R.raw.snake,
            emoji = "🐍"
        ),
        SoundItem(
            id = "wild_squirrel",
            name = "Squirrel",
            soundText = "Chitter-chirp!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_bear,
            soundRes = R.raw.squirrel,
            emoji = "🐿️"
        ),
        SoundItem(
            id = "wild_tiger",
            name = "Tiger",
            soundText = "Grrr-Roar!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_lion,
            soundRes = R.raw.tiger,
            emoji = "🐯"
        ),
        SoundItem(
            id = "wild_wolf",
            name = "Wolf",
            soundText = "Awoo!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_dog,
            soundRes = R.raw.wolf,
            emoji = "🐺"
        ),
        SoundItem(
            id = "wild_zebra",
            name = "Zebra",
            soundText = "Bark-neigh!",
            category = SoundCategory.WILD,
            imageRes = R.drawable.ic_horse,
            soundRes = R.raw.zebra,
            emoji = "🦓"
        ),

        // ==================== OCEAN CATEGORY (A-Z) ====================
        SoundItem(
            id = "ocean_dolphin",
            name = "Dolphin",
            soundText = "Click-whistle!",
            category = SoundCategory.OCEAN,
            imageRes = R.drawable.ic_duck,
            soundRes = R.raw.dolphin,
            emoji = "🐬"
        ),
        SoundItem(
            id = "ocean_otter",
            name = "Otter",
            soundText = "Chirp-squeak!",
            category = SoundCategory.OCEAN,
            imageRes = R.drawable.ic_bear,
            soundRes = R.raw.otter,
            emoji = "🦦"
        ),
        SoundItem(
            id = "ocean_sea_lion",
            name = "Sea Lion",
            soundText = "Arf-arf!",
            category = SoundCategory.OCEAN,
            imageRes = R.drawable.ic_dog,
            soundRes = R.raw.sea_lion,
            emoji = "🦭"
        ),
        SoundItem(
            id = "ocean_seal",
            name = "Seal",
            soundText = "Bark-bark!",
            category = SoundCategory.OCEAN,
            imageRes = R.drawable.ic_dog,
            soundRes = R.raw.seal,
            emoji = "🦭"
        ),
        SoundItem(
            id = "ocean_walrus",
            name = "Walrus",
            soundText = "Bellow-grunt!",
            category = SoundCategory.OCEAN,
            imageRes = R.drawable.ic_elephant,
            soundRes = R.raw.walrus,
            emoji = "🦭"
        ),
        SoundItem(
            id = "ocean_whale",
            name = "Whale",
            soundText = "Woooo-sing!",
            category = SoundCategory.OCEAN,
            imageRes = R.drawable.ic_elephant,
            soundRes = R.raw.whale,
            emoji = "🐳"
        ),

        // ==================== BIRDS CATEGORY (A-Z) ====================
        SoundItem(
            id = "birds_crow",
            name = "Crow",
            soundText = "Caw-caw!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_crow,
            soundRes = R.raw.crow,
            emoji = "🐦",
            useDrawable = true
        ),
        SoundItem(
            id = "birds_cuckoo",
            name = "Cuckoo",
            soundText = "Cuckoo!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_owl,
            soundRes = R.raw.cuckoo,
            emoji = "🐦"
        ),
        SoundItem(
            id = "birds_eagle",
            name = "Eagle",
            soundText = "Screech!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_parrot,
            soundRes = R.raw.eagle,
            emoji = "🦅"
        ),
        SoundItem(
            id = "birds_flamingo",
            name = "Flamingo",
            soundText = "Honk!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_duck,
            soundRes = R.raw.flamingo,
            emoji = "🦩"
        ),
        SoundItem(
            id = "birds_hawk",
            name = "Hawk",
            soundText = "Kee-eer!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_parrot,
            soundRes = R.raw.hawk,
            emoji = "🦅"
        ),
        SoundItem(
            id = "birds_kookaburra",
            name = "Kookaburra",
            soundText = "Ha-ha-ha!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_parrot,
            soundRes = R.raw.kookaburra,
            emoji = "🐦"
        ),
        SoundItem(
            id = "birds_owl",
            name = "Owl",
            soundText = "Hoot hoot!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_owl,
            soundRes = R.raw.owl,
            emoji = "🦉"
        ),
        SoundItem(
            id = "birds_parrot",
            name = "Parrot",
            soundText = "Squawk!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_parrot,
            soundRes = R.raw.parrot,
            emoji = "🦜"
        ),
        SoundItem(
            id = "birds_peacock",
            name = "Peacock",
            soundText = "May-awe!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_parrot,
            soundRes = R.raw.peacock,
            emoji = "🦚"
        ),
        SoundItem(
            id = "birds_pelican",
            name = "Pelican",
            soundText = "Grunt!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_pelican,
            soundRes = R.raw.pelican,
            emoji = "🦤",
            useDrawable = true
        ),
        SoundItem(
            id = "birds_penguin",
            name = "Penguin",
            soundText = "Honk!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_duck,
            soundRes = R.raw.penguin,
            emoji = "🐧"
        ),
        SoundItem(
            id = "birds_pigeon",
            name = "Pigeon",
            soundText = "Coo!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_owl,
            soundRes = R.raw.pigeon,
            emoji = "🕊️"
        ),
        SoundItem(
            id = "birds_seagull",
            name = "Seagull",
            soundText = "Caw-squawk!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_duck,
            soundRes = R.raw.seagull,
            emoji = "🕊️"
        ),
        SoundItem(
            id = "birds_sparrow",
            name = "Sparrow",
            soundText = "Chirp-chirp!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_owl,
            soundRes = R.raw.sparrow,
            emoji = "🐦"
        ),
        SoundItem(
            id = "birds_swan",
            name = "Swan",
            soundText = "Hiss-honk!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_duck,
            soundRes = R.raw.swan,
            emoji = "🦢"
        ),
        SoundItem(
            id = "birds_toucan",
            name = "Toucan",
            soundText = "Croak-squawk!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_parrot,
            soundRes = R.raw.toucan,
            emoji = "🦜"
        ),
        SoundItem(
            id = "birds_woodpecker",
            name = "Woodpecker",
            soundText = "Rat-a-tat!",
            category = SoundCategory.BIRDS,
            imageRes = R.drawable.ic_parrot,
            soundRes = R.raw.woodpecker,
            emoji = "🐦"
        ),

        // ==================== BUGS CATEGORY (A-Z) ====================
        SoundItem(
            id = "bugs_cicada",
            name = "Cicada",
            soundText = "Bzzzz-eee!",
            category = SoundCategory.BUGS,
            imageRes = R.drawable.ic_duck,
            soundRes = R.raw.cicada,
            emoji = "🪲"
        ),
        SoundItem(
            id = "bugs_cricket",
            name = "Cricket",
            soundText = "Chirp-chirp!",
            category = SoundCategory.BUGS,
            imageRes = R.drawable.ic_frog,
            soundRes = R.raw.cricket,
            emoji = "🦗"
        ),
        SoundItem(
            id = "bugs_fly",
            name = "Fly",
            soundText = "Bzzz-buzz!",
            category = SoundCategory.BUGS,
            imageRes = R.drawable.ic_duck,
            soundRes = R.raw.fly,
            emoji = "🪰"
        ),
        SoundItem(
            id = "bugs_grasshopper",
            name = "Grasshopper",
            soundText = "Zzz-chirp!",
            category = SoundCategory.BUGS,
            imageRes = R.drawable.ic_frog,
            soundRes = R.raw.grasshopper,
            emoji = "🦗"
        ),
        SoundItem(
            id = "bugs_mosquito",
            name = "Mosquito",
            soundText = "Bzzz-eeee!",
            category = SoundCategory.BUGS,
            imageRes = R.drawable.ic_duck,
            soundRes = R.raw.mosquito,
            emoji = "🦟"
        ),

        // ==================== NATURE CATEGORY (A-Z) ====================
        SoundItem(
            id = "nature_campfire",
            name = "Campfire",
            soundText = "Crackle-pop!",
            category = SoundCategory.NATURE,
            imageRes = R.drawable.ic_bell,
            soundRes = R.raw.campfire,
            emoji = "🔥"
        ),
        SoundItem(
            id = "nature_ocean_waves",
            name = "Ocean Waves",
            soundText = "Whoosh-shhh!",
            category = SoundCategory.NATURE,
            imageRes = R.drawable.ic_bell,
            soundRes = R.raw.ocean_waves,
            emoji = "🌊"
        ),
        SoundItem(
            id = "nature_rain",
            name = "Rain",
            soundText = "Pitter-patter!",
            category = SoundCategory.NATURE,
            imageRes = R.drawable.ic_bell,
            soundRes = R.raw.rain,
            emoji = "🌧️"
        ),
        SoundItem(
            id = "nature_thunder",
            name = "Thunder",
            soundText = "Boom-rumble!",
            category = SoundCategory.NATURE,
            imageRes = R.drawable.ic_bell,
            soundRes = R.raw.thunder,
            emoji = "⛈️"
        ),
        SoundItem(
            id = "nature_wind",
            name = "Wind",
            soundText = "Whoooo-shh!",
            category = SoundCategory.NATURE,
            imageRes = R.drawable.ic_bell,
            soundRes = R.raw.wind,
            emoji = "💨"
        ),

        // ==================== INSTRUMENTS CATEGORY (A-Z) ====================
        SoundItem(
            id = "instruments_accordion",
            name = "Accordion",
            soundText = "Whee-oo-hum!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_harmonium,
            soundRes = R.raw.accordion,
            emoji = "🪗"
        ),
        SoundItem(
            id = "instruments_banjo",
            name = "Banjo",
            soundText = "Plink-twang!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_guitar,
            soundRes = R.raw.banjo,
            emoji = "🪕"
        ),
        SoundItem(
            id = "instruments_bongo",
            name = "Bongo",
            soundText = "Bong-bongo!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_drum,
            soundRes = R.raw.bongo,
            emoji = "🪘"
        ),
        SoundItem(
            id = "instruments_damru",
            name = "Damru",
            soundText = "Dug-dug!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_damru,
            soundRes = R.raw.damru,
            emoji = "🪘",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_dhol",
            name = "Dhol",
            soundText = "Dham-dham!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_dhol,
            soundRes = R.raw.dhol,
            emoji = "🥁",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_drum",
            name = "Drum",
            soundText = "Boom-boom!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_drum,
            soundRes = R.raw.drum,
            emoji = "🥁",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_flute",
            name = "Flute",
            soundText = "Pee-pee-too!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_flute,
            soundRes = R.raw.flute,
            emoji = "🪈",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_ghungroo",
            name = "Ghungroo",
            soundText = "Chhan-chhan!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_ghungroo,
            soundRes = R.raw.ghungroo,
            emoji = "🔔",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_guitar",
            name = "Guitar",
            soundText = "Strum-strum!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_guitar,
            soundRes = R.raw.guitar,
            emoji = "🎸",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_harmonium",
            name = "Harmonium",
            soundText = "Sa-re-ga-ma!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_harmonium,
            soundRes = R.raw.harmonium,
            emoji = "🎹",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_harp",
            name = "Harp",
            soundText = "Shimmer-gliss!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_guitar,
            soundRes = R.raw.harp,
            emoji = "🎶"
        ),
        SoundItem(
            id = "instruments_karatal",
            name = "Karatal",
            soundText = "Chink-chink!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_karatal,
            soundRes = R.raw.karatal,
            emoji = "🪘",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_mridangam",
            name = "Mridangam",
            soundText = "Tha-dhi-gi-na!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_mridangam,
            soundRes = R.raw.mridangam,
            emoji = "🪘",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_piano",
            name = "Piano",
            soundText = "Plink-plonk!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_piano,
            soundRes = R.raw.piano,
            emoji = "🎹",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_sarangi",
            name = "Sarangi",
            soundText = "Sur-tan!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_sarangi,
            soundRes = R.raw.sarangi,
            emoji = "🎻",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_saxophone",
            name = "Saxophone",
            soundText = "Doo-bee-doo!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_trumpet,
            soundRes = R.raw.saxophone,
            emoji = "🎷"
        ),
        SoundItem(
            id = "instruments_shankh",
            name = "Shankh",
            soundText = "Shankh-naad!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_shankh,
            soundRes = R.raw.shankh,
            emoji = "🐚",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_shehnai",
            name = "Shehnai",
            soundText = "Pee-poo-too!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_shehnai,
            soundRes = R.raw.shehnai,
            emoji = "🎺",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_sitar",
            name = "Sitar",
            soundText = "Tring-tring!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_sitar,
            soundRes = R.raw.sitar,
            emoji = "🪕",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_tabla",
            name = "Tabla",
            soundText = "Dha-dhin-ta!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_tabla,
            soundRes = R.raw.tabla,
            emoji = "🪘",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_tanpura",
            name = "Tanpura",
            soundText = "Goonj-tan!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_tanpura,
            soundRes = R.raw.tanpura,
            emoji = "🪕",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_trumpet",
            name = "Trumpet",
            soundText = "Toot-toot!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_trumpet,
            soundRes = R.raw.trumpet,
            emoji = "🎺",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_veena",
            name = "Veena",
            soundText = "Meend-tring!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_veena,
            soundRes = R.raw.veena,
            emoji = "🪕",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_violin",
            name = "Violin",
            soundText = "Zing-zing!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_violin,
            soundRes = R.raw.violin,
            emoji = "🎻",
            useDrawable = true
        ),
        SoundItem(
            id = "instruments_xylophone",
            name = "Xylophone",
            soundText = "Ding-ding-dong!",
            category = SoundCategory.INSTRUMENTS,
            imageRes = R.drawable.ic_xylophone,
            soundRes = R.raw.xylophone,
            emoji = "🎼",
            useDrawable = true
        ),

        // ==================== VEHICLES CATEGORY (A-Z) ====================
        SoundItem(
            id = "vehicles_airplane",
            name = "Airplane",
            soundText = "Whoosh!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.airplane,
            emoji = "✈️"
        ),
        SoundItem(
            id = "vehicles_ambulance",
            name = "Ambulance",
            soundText = "Wail-siren!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.ambulance,
            emoji = "🚑"
        ),
        SoundItem(
            id = "vehicles_bicycle",
            name = "Bicycle",
            soundText = "Ring-ring!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.bicycle,
            emoji = "🚲"
        ),
        SoundItem(
            id = "vehicles_boat",
            name = "Boat",
            soundText = "Horn-toot!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.boat,
            emoji = "⛵"
        ),
        SoundItem(
            id = "vehicles_bus",
            name = "Bus",
            soundText = "Honk-beep!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.bus,
            emoji = "🚌"
        ),
        SoundItem(
            id = "vehicles_car",
            name = "Car",
            soundText = "Vroom vroom!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.car,
            emoji = "🚗"
        ),
        SoundItem(
            id = "vehicles_firetruck",
            name = "Firetruck",
            soundText = "Wee-woo-siren!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.firetruck,
            emoji = "🚒"
        ),
        SoundItem(
            id = "vehicles_helicopter",
            name = "Helicopter",
            soundText = "Chop-chop!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.helicopter,
            emoji = "🚁"
        ),
        SoundItem(
            id = "vehicles_motorbike",
            name = "Motorbike",
            soundText = "Vroom-rev!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.motorbike,
            emoji = "🏍️"
        ),
        SoundItem(
            id = "vehicles_police_car",
            name = "Police Car",
            soundText = "Wail-siren!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.police_car,
            emoji = "🚓"
        ),
        SoundItem(
            id = "vehicles_rocket",
            name = "Rocket",
            soundText = "Blast-off!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.rocket,
            emoji = "🚀"
        ),
        SoundItem(
            id = "vehicles_ship",
            name = "Ship",
            soundText = "Bwoooo-horn!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.ship,
            emoji = "🚢"
        ),
        SoundItem(
            id = "vehicles_subway",
            name = "Subway",
            soundText = "Whoosh-chime!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_train,
            soundRes = R.raw.subway,
            emoji = "🚇"
        ),
        SoundItem(
            id = "vehicles_tractor",
            name = "Tractor",
            soundText = "Chug-chug!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.tractor,
            emoji = "🚜"
        ),
        SoundItem(
            id = "vehicles_train",
            name = "Train",
            soundText = "Choo-choo!",
            category = SoundCategory.VEHICLES,
            imageRes = R.drawable.ic_train,
            soundRes = R.raw.train,
            emoji = "🚂"
        ),

        // ==================== MORE CATEGORY (A-Z) ====================
        SoundItem(
            id = "more_alarm_clock",
            name = "Alarm Clock",
            soundText = "Ring-a-ling!",
            category = SoundCategory.MORE,
            imageRes = R.drawable.ic_clock,
            soundRes = R.raw.alarm_clock,
            emoji = "⏰"
        ),
        SoundItem(
            id = "more_applause",
            name = "Applause",
            soundText = "Clap-clap!",
            category = SoundCategory.MORE,
            imageRes = R.drawable.ic_bell,
            soundRes = R.raw.applause,
            emoji = "👏"
        ),
        SoundItem(
            id = "more_bell",
            name = "Bell",
            soundText = "Ding-dong!",
            category = SoundCategory.MORE,
            imageRes = R.drawable.ic_bell,
            soundRes = R.raw.bell,
            emoji = "🔔"
        ),
        SoundItem(
            id = "more_camera",
            name = "Camera",
            soundText = "Click-flash!",
            category = SoundCategory.MORE,
            imageRes = R.drawable.ic_clock,
            soundRes = R.raw.camera,
            emoji = "📷"
        ),
        SoundItem(
            id = "more_clock",
            name = "Clock",
            soundText = "Tick-tock!",
            category = SoundCategory.MORE,
            imageRes = R.drawable.ic_clock,
            soundRes = R.raw.clock,
            emoji = "🕰️"
        ),
        SoundItem(
            id = "more_door_knock",
            name = "Door Knock",
            soundText = "Knock-knock!",
            category = SoundCategory.MORE,
            imageRes = R.drawable.ic_doorbell,
            soundRes = R.raw.door_knock,
            emoji = "🚪"
        ),
        SoundItem(
            id = "more_doorbell",
            name = "Doorbell",
            soundText = "Ding-dong!",
            category = SoundCategory.MORE,
            imageRes = R.drawable.ic_doorbell,
            soundRes = R.raw.doorbell,
            emoji = "🔔",
            useDrawable = true
        ),
        SoundItem(
            id = "more_laugh",
            name = "Laugh",
            soundText = "Ha-ha-hee!",
            category = SoundCategory.MORE,
            imageRes = R.drawable.ic_bell,
            soundRes = R.raw.laugh,
            emoji = "😄"
        ),
        SoundItem(
            id = "more_phone",
            name = "Phone",
            soundText = "Ring-ring!",
            category = SoundCategory.MORE,
            imageRes = R.drawable.ic_bell,
            soundRes = R.raw.phone,
            emoji = "📞"
        ),
        SoundItem(
            id = "more_siren",
            name = "Siren",
            soundText = "Wee-woo!",
            category = SoundCategory.MORE,
            imageRes = R.drawable.ic_car,
            soundRes = R.raw.siren,
            emoji = "🚨"
        ),
        SoundItem(
            id = "more_whistle",
            name = "Whistle",
            soundText = "Tweet-tweet!",
            category = SoundCategory.MORE,
            imageRes = R.drawable.ic_whistle,
            soundRes = R.raw.whistle,
            emoji = "📯",
            useDrawable = true
        )
    )

    /**
     * Returns items for a category sorted strictly in alphabetical order (A to Z).
     */
    fun getSoundsByCategory(category: SoundCategory): List<SoundItem> {
        return allSounds.filter { it.category == category }.sortedBy { it.name }
    }
}
