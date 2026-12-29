package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;

/** Stable ordering from the two collection sheets. IDs 60-119 are Halloween, 120-179 Christmas. */
final class Holiday {
    static final int FIRST=60, PER_THEME=60, GEAR_PRIZE=106, EGG_PRIZE=98;
    static final String[] NAMES=("""
        Chapeau de sorcier|Chapeau ensorcelé|Chapeau du chaos|Chapeau citrouille|Chapeau vampire|Chapeau squelette|Chapeau araignée|Chapeau démoniaque|Chapeau spectral|Chapeau ensanglanté
        Couronne d’ombre|Couronne arachnéenne|Couronne de crânes|Couronne de citrouilles|Couronne spectrale|Couronne maudite|Couronne vampirique|Couronne démoniaque|Couronne de l’au-delà|Couronne du Reaper
        Écharpe d’ombre|Écharpe spectrale|Écharpe araignée|Écharpe citrouille|Écharpe ensorcelée|Écharpe vampire|Écharpe squelettique|Écharpe démoniaque|Écharpe putride|Écharpe de l’au-delà
        Cape de sorcier|Cape spectrale|Cape arachnéenne|Cape citrouille|Cape vampire|Cape squelette|Cape démoniaque|Cape putride|Cape de l’au-delà|Cape du Reaper
        Harnais ensorcelé|Harnais arachnéen|Harnais squelette|Harnais citrouille|Harnais vampire|Harnais démoniaque|Harnais putride|Harnais spectral|Harnais du chaos|Harnais du Reaper
        Ailes d’ombre|Ailes spectrales|Ailes arachnéennes|Ailes de citrouille|Ailes vampiriques|Ailes démoniaques|Ailes putrides|Ailes de l’au-delà|Ailes du chaos|Ailes du Reaper
        Bonnet de Noël|Bonnet étoilé|Bonnet givré|Bonnet polaire|Bonnet renne|Bonnet lutin|Bonnet cadeau|Bonnet sucre|Couronne de Noël|Couronne givrée
        Couronne étoilée|Couronne de houx|Couronne polaire|Couronne lumineuse|Écharpe de Noël|Écharpe givrée|Écharpe étoilée|Écharpe polaire|Écharpe à grelots|Écharpe cocooning
        Cape de Noël|Cape givrée|Cape étoilée|Cape polaire|Cape du Père Noël|Cape du renne|Cape lutin|Cape cadeau|Cape festive|Cape de neige
        Harnais de Noël|Harnais givré|Harnais étoilé|Harnais doré|Harnais polaire|Harnais lutin|Harnais renne|Harnais cadeau|Harnais festif|Harnais lumineux
        Ailes de Noël|Ailes givrées|Ailes étoilées|Ailes polaires|Ailes de renne|Ailes lutin|Ailes cadeau|Ailes festives|Ailes lumineuses|Ailes de neige
        Collier cloche|Collier étoilé|Collier flocon|Collier cadeau|Collier renne|Collier houx|Collier sucré|Collier polaire|Collier lumineux|Collier royal de Noël
        """).strip().split("[|\\n]");

    static int slot(int piece) {
        int n=piece-FIRST;
        if(n<20 || n>=60 && n<74) return 3;
        if(n<30 || n>=70 && n<80 || n>=110) return 0;
        if(n<40 || n>=80 && n<90) return 2;
        if(n<50 || n>=90 && n<100) return 1;
        return 4;
    }

    static int piece(int item) { return item-GEAR_PRIZE+FIRST; }

    static void deliver(CompoundTag wallet, Catalog.Prize reward) {
        var t=Pets.data(wallet);
        if(reward.item()<GEAR_PRIZE) Pets.add(t,"egg"+(reward.item()-EGG_PRIZE),reward.amount());
        else {
            int p=piece(reward.item());
            if(PetGear.power(t,p)>0) Pets.add(t,"dust",10);
            else t.putInt("power"+p,1);
        }
    }
}
