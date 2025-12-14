package pacote;

import java.rmi.server.UnicastRemoteObject;
import java.rmi.registry.LocateRegistry;
import java.rmi.RemoteException;
import java.util.*;
import pacote.GameRMI;

public class MiddlewareServerGame extends UnicastRemoteObject implements GameRMI {

    private static final int LINHAS = 4;
    private static final int COLUNAS = 3;
    private static final int MAX_JOGADORES = 4;

    private int[][] matrizResultado = new int[LINHAS][COLUNAS];
    private boolean[][] matrizRevelado = new boolean[LINHAS][COLUNAS];

    private int jogadorAtual = 0;
    private int[] pontos = new int[MAX_JOGADORES];

    private int selLinha = -1;
    private int selColuna = -1;

    private int jogadoresConectados = 0;

    private Map<Integer, Queue<String>> filaEventos = new HashMap<>();

    public MiddlewareServerGame() throws RemoteException {
        gerarMatriz();
    }

    public static void main(String[] args) throws Exception {
        LocateRegistry.createRegistry(1099);
        MiddlewareServerGame server = new MiddlewareServerGame();
        java.rmi.Naming.rebind("GameRMI", server);
        System.out.println("🎮 Middleware RMI iniciado");
    }

    // ================= MATRIZ =================
    private void gerarMatriz() {
        List<Integer> valores = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            valores.add(i);
            valores.add(i);
        }
        Collections.shuffle(valores);

        Iterator<Integer> it = valores.iterator();
        for (int i = 0; i < LINHAS; i++) {
            for (int j = 0; j < COLUNAS; j++) {
                matrizResultado[i][j] = it.next();
                matrizRevelado[i][j] = false;
            }
        }
    }

    // ================= RMI =================
    @Override
    public synchronized int registrarJogador() throws RemoteException {
        int id = jogadoresConectados++;
        filaEventos.put(id, new LinkedList<>());
        filaEventos.get(id).add("ID;" + id);

        if (id == 0) {
            broadcast("VEZ;0");
        }

        return id;
    }

    @Override
    public synchronized void jogar(int jogador, int l, int c) throws RemoteException {
        if (jogador != jogadorAtual) {
            return;
        }
        if (matrizRevelado[l][c]) {
            return;
        }

        int valor = matrizResultado[l][c];
        broadcast("REVELAR;" + l + ";" + c + ";" + valor);

        if (selLinha == -1) {
            selLinha = l;
            selColuna = c;
        } else {
            int v1 = matrizResultado[selLinha][selColuna];
            int v2 = valor;

            if (v1 == v2) {
                matrizRevelado[selLinha][selColuna] = true;
                matrizRevelado[l][c] = true;
                pontos[jogador]++;
                broadcast("PONTO;" + jogador + ";" + pontos[jogador]);
            } else {
                int l1 = selLinha;
                int c1 = selColuna;
                int l2 = l;
                int c2 = c;

                // agenda o esconder sem travar o RMI
                new Thread(() -> {
                    try {
                        Thread.sleep(1500); // 3 segundos
                    } catch (Exception e) {
                    }

                    synchronized (MiddlewareServerGame.this) {
                        broadcast("ESCONDER;" + l1 + ";" + c1 + ";" + l2 + ";" + c2);
                        jogadorAtual = (jogadorAtual + 1) % jogadoresConectados;
                        broadcast("VEZ;" + jogadorAtual);
                    }
                }).start();
            }

            selLinha = -1;
            selColuna = -1;
            verificarFim();
        }
    }

    @Override
    public synchronized String[] obterEventos(int jogadorId) throws RemoteException {
        Queue<String> fila = filaEventos.get(jogadorId);
        List<String> eventos = new ArrayList<>();

        while (!fila.isEmpty()) {
            eventos.add(fila.poll());
        }

        return eventos.toArray(new String[0]);
    }

    // ================= FIM =================
    private void verificarFim() {
        for (int i = 0; i < LINHAS; i++) {
            for (int j = 0; j < COLUNAS; j++) {
                if (!matrizRevelado[i][j]) {
                    return;
                }
            }
        }

        int vencedor = 0;
        for (int i = 1; i < jogadoresConectados; i++) {
            if (pontos[i] > pontos[vencedor]) {
                vencedor = i;
            }
        }

        broadcast("FIM;" + vencedor);
    }

    // ================= UTILS =================
    private void broadcast(String msg) {
        for (Queue<String> fila : filaEventos.values()) {
            fila.add(msg);
        }
        System.out.println(">> " + msg);
    }
}
