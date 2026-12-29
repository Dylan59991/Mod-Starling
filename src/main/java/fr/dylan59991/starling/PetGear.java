package fr.dylan59991.starling;

import net.minecraft.nbt.CompoundTag;
import static fr.dylan59991.starling.Pets.*;

/** Each piece has a single wearer. Inventory keys are independent of pet ownership. */
final class PetGear {
    static final String[] SLOT={"Collier","Plastron","Bottes","Médaillon","Ailes"};
    static final String[] SET={"Feu","Défense","Vitesse","Magie","Soleil","Ombre"};
    static final String[] BONUS={"Dégâts de feu","Défense","Vitesse","Magie","Vie","Attaque"};
    static final int SIZE=60;
    static int set(int piece) { return piece%30/5; }
    static int required(int piece) { return piece>=30?30:piece>=15?5:1; }
    static int owner(CompoundTag t,int piece) { return t.getInt("wear"+piece)-1; }
    static int worn(CompoundTag t,int pet,int slot) { return t.getInt("w"+pet+"_"+slot)-1; }
    static int power(CompoundTag t,int piece) { return t.getInt("power"+piece); }
    static int pieces(CompoundTag t,int pet,int set) {
        int n=0;
        for(int i=0;i<5;i++) {
            int p=worn(t,pet,i);
            if(p>=0 && set(p)==set) n++;
        }
        return n;
    }
    static int base(CompoundTag t,int piece) {
        return (piece>=30?12:piece>=15?8:4)+2*(power(t,piece)-1);
    }
    static int bonus(CompoundTag t,int pet,int slot,int value) {
        int equipped=worn(t,pet,slot);
        if(equipped>=0) value+=base(t,equipped)*(slot==0?10:1);
        int[] sets={4,5,1,2,3};
        if(pieces(t,pet,sets[slot])>=2) value+=value/10;
        if(slot==3) for(int s=0;s<6;s++) if(pieces(t,pet,s)>=4) value+=value/5;
        return value;
    }
    static void takeOff(CompoundTag t,int id,int slot) {
        int p=worn(t,id,slot);
        if(p<0) return;
        t.remove("wear"+p);
        t.remove("w"+id+"_"+slot);
    }
    static String change(CompoundTag wallet,CompoundTag t,int id,int piece,String action) {
        if(piece>=SIZE || piece<0) return "Équipement inconnu";
        int slot=piece%5,lv=power(t,piece);
        if(action.equals("purchase")) {
            if(lv!=0 || !pay(wallet,"coins",price(piece))) return "Déjà obtenu ou pièces insuffisantes";
            t.putInt("power"+piece,1);
            return "Pièce ajoutée à l’inventaire";
        }
        if(lv==0) return "Objet non acquis";
        switch(action) {
            case "equip" -> {
                if(level(t,id)<required(piece)) return "Niveau requis • "+required(piece);
                if(owner(t,piece)>=0) return "Retire cette pièce de son porteur";
                takeOff(t,id,slot);
                t.putInt("wear"+piece,id+1);
                t.putInt("w"+id+"_"+slot,piece+1);
                return "Équipement installé";
            }
            case "upgrade" -> {
                if(lv>=5) return "Niveau maximal";
                if(!pay(t,"dust",lv*5)) return "Poudre insuffisante";
                add(t,"power"+piece,1);
                return "Équipement amélioré";
            }
            case "remove" -> {
                if(owner(t,piece)!=id) return "Cet objet n’est pas équipé ici";
                takeOff(t,id,slot);
                return "Équipement retiré";
            }
        }
        return "Action inconnue";
    }
    static int price(int piece) { return piece>=30?600:piece>=15?300:150; }
}
