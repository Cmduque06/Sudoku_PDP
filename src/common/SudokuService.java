package common;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface SudokuService extends Remote {
    int[][] generarSudoku4x4() throws RemoteException;

    int[][] generarSudoku9x9() throws RemoteException;

    int[][] generarSudoku16x16() throws RemoteException;

    /**
     * Valida si la matriz dada es una solución válida de Sudoku.
     * @param matriz 
     * @return
     * @throws RemoteException 
     */
    boolean validarSolucionSudoku(int[][] matriz) throws RemoteException;
}
