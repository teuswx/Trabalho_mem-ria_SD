package pacote;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface GameRMI extends Remote {

    int registrarJogador() throws RemoteException;

    void jogar(int jogadorId, int linha, int coluna) throws RemoteException;

    String[] obterEventos(int jogadorId) throws RemoteException;
}
