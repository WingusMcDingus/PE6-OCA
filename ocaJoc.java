import java.util.Scanner;
import java.util.Random;

public class ocaJoc {
    static String[] noms;
    static int[] posicio;
    static int[] tornsBloquejat;
    static int numJugadors;
    static int[] destinacio;
    static String[] missatge;

    public static void main(String[] args) {
        ocaJoc joc = new ocaJoc();
        joc.iniciarJoc();
    }

    public void iniciarJoc() {
        Scanner scanner = new Scanner(System.in);
        numJugadors = 0;
        System.out.println("Benvingut al joc de l'Oca!");
        do {
            System.out.print("Introdueix nombre de jugadors (2-4): ");
            numJugadors = scanner.nextInt();
        } while (numJugadors < 2 || numJugadors > 4);
        noms = new String[numJugadors];
        posicio = new int[numJugadors];
        tornsBloquejat = new int[numJugadors];

        for (int i = 0; i < numJugadors; i++) {
            System.out.print("Introdueix el nom del jugador " + (i + 1) + ": ");
            noms[i] = scanner.next();
        }
        System.out.println("Els jugadors són:");
        for (String nom : noms) {
            System.out.println("- " + nom);
        }
        destinacio = new int[64];
        for (int i = 0; i < 64; i++) {
            destinacio[i] = -1;
        }
        System.out.print("L'ordre sera del primer jugador al ultim introduit");
        System.out.println("\nComença el joc!");
        loopJoc();
    }
    public void tauler() {
        // Oca
        int[] oques = {5,9,14,18,23,27,32,36,41,45,50,54,59};
        for (int i = 0; i < oques.length; i++) {
            missatge[oques[i]] = "De oca en oca y tiro porque me toca.";
            if (i < oques.length - 1)
                destinacio[oques[i]] = oques[i + 1];
            else
                destinacio[oques[i]] = 63;
        }

        // Ponts
        missatge[6] = missatge[12] = "De puente a puente y tiro porque me lleva la corriente.";
        destinacio[6] = 12;
        destinacio[12] = 6;

        // Fonda
        missatge[19] = "Has caigut a la fonda. Perds un torn.";

        // Daus
        missatge[26] = "De dado a dado y tiro porque me ha tocado.";

        // Pou
        missatge[31] = "Has caigut al pou. Perds dos torns.";
        
        // Laberint
        missatge[42] = "Has caigut al laberint. Tornes a la casella 39.";
        destinacio[42] = 39;

        // Presó
        missatge[52] = "Has caigut a la presó. Perds tres torns.";

        // Daus
        missatge[53] = "De dado a dado y tiro porque me ha tocado.";

        // Mort
        missatge[58] = "Has caigut a la mort. Tornes al principi.";
        destinacio[58] = 0;

        // Final
        missatge[63] = "Has arribat al jardí de l'oca!";
    }
    public void aplicarCasella(int torn) {
        int pos = posicio[torn];

        if (missatge[pos] != null) {
            System.out.println("Casella " + pos + ": " + missatge[pos]);
        }

        // FONDA
        if (pos == 19) {
            tornsBloquejat[torn] = 1;
        }

        // POU
        if (pos == 31) {
            tornsBloquejat[torn] = 2;
        }

        // PRESÓ
        if (pos == 52) {
            tornsBloquejat[torn] = 3;
    }

        // Caselles amb moviment
        if (destinacio[pos] != -1) {
            posicio[torn] = destinacio[pos];
        }
    }
    public void loopJoc() {
        Scanner sc = new Scanner(System.in);
        boolean jocAcabat = false;

        // Inicialitzar tauler
        destinacio = new int[64];
        for (int i = 0; i < 64; i++) destinacio[i] = -1;
        missatge = new String[64];
        tauler();

        while (!jocAcabat) {
            for (int i = 0; i < numJugadors; i++) {

                // Comprovar si està bloquejat
                if (tornsBloquejat[i] > 0) {
                    System.out.println(noms[i] + " està bloquejat. Li queden " + tornsBloquejat[i] + " torn(s).");
                    tornsBloquejat[i]--;
                    continue;
                }

                boolean tornaATirar; 
                do {
                    tornaATirar = false;

                    // Mostrar posició inicial del torn
                    System.out.println("\nÉs el torn de " + noms[i]);
                    System.out.println(noms[i] + " està a la casella " + posicio[i]);

                    System.out.print(">> Prem ENTER per tirar els daus...");
                    sc.nextLine();

                    int dau1, dau2, suma;

                    // Si estem sobre 60, només 1 dau
                    if (posicio[i] >= 60) {
                        dau1 = tirarDau();
                        dau2 = 0;
                        suma = dau1;
                        System.out.println("! Tirada de nomes un dau (per estar a sobre 60)");
                    } 
                    else {
                        dau1 = tirarDau();
                        dau2 = tirarDau();
                        suma = dau1 + dau2;
                    }

                    System.out.println("Has obtingut un " + dau1 + (dau2 > 0 ? " i " + dau2 : "") + " = " + suma);

                    // Mou el jugador
                    posicio[i] += suma;

                    // Si passa de 63, retrocedeix exactament
                    if (posicio[i] > 63) {
                        posicio[i] = 63 - (posicio[i] - 63);
                        System.out.println("Passes de 63 Retrocedeixes a la casella " + posicio[i]);
                    }

                    // Aplicar funció casella
                    aplicarCasella(i);

                    // Mostrar posició final del torn
                    System.out.println(noms[i] + " acaba el torn a la casella " + posicio[i]);

                    // Comprovació victoria
                    if (posicio[i] == 63) {
                        System.out.println(noms[i] + " ha guanyat el joc!");
                        jocAcabat = true;
                        break;
                    }
                    // Funció tornar a tirar
                    String missatgePosicio = missatge[posicio[i]];
                    if (missatgePosicio != null && (missatgePosicio.contains("oca") || missatgePosicio.contains("puente"))) {
                        System.out.println(noms[i] + " torna a tirar!");
                        tornaATirar = true;
                    }

            } while (tornaATirar);
            if (jocAcabat) {
                break;
            }
            }
        }
    }
    public int tirarDau() {
        Random rand = new Random();
        return rand.nextInt(6) + 1;
    }
}