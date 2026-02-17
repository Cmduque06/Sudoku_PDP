package server;

import common.SudokuService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class SudokuServiceImpl extends UnicastRemoteObject implements SudokuService {
    private final Random random = new Random();

    public SudokuServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public int[][] generarSudoku4x4() {
        return generarSudoku(2);
    }

    @Override
    public int[][] generarSudoku9x9() {
        return generarSudoku(3);
    }

    @Override
    public int[][] generarSudoku16x16() {
        return generarSudoku(4);
    }

    @Override
    public boolean validarSolucionSudoku(int[][] matriz) throws RemoteException {
        if (matriz == null || matriz.length == 0 || matriz.length != matriz[0].length) return false;
        int n = matriz.length;
        int base = (int) Math.round(Math.sqrt(n));
        if (base * base != n) return false;
        boolean[] seen = new boolean[n + 1];

        // Validar filas
        for (int i = 0; i < n; i++) {
            java.util.Arrays.fill(seen, false);
            for (int j = 0; j < n; j++) {
                int val = matriz[i][j];
                if (val < 1 || val > n || seen[val]) return false;
                seen[val] = true;
            }
        }
        // Validar columnas
        for (int j = 0; j < n; j++) {
            java.util.Arrays.fill(seen, false);
            for (int i = 0; i < n; i++) {
                int val = matriz[i][j];
                if (val < 1 || val > n || seen[val]) return false;
                seen[val] = true;
            }
        }
        // Validar bloques
        for (int br = 0; br < n; br += base) {
            for (int bc = 0; bc < n; bc += base) {
                java.util.Arrays.fill(seen, false);
                for (int r = 0; r < base; r++) {
                    for (int c = 0; c < base; c++) {
                        int val = matriz[br + r][bc + c];
                        if (val < 1 || val > n || seen[val]) return false;
                        seen[val] = true;
                    }
                }
            }
        }
        return true;
    }

    private int[][] generarSudoku(int base) {
        int size = base * base;
        int[] numeros = shuffledRange(1, size);
        int[] filas = shuffledIndices(size, base);
        int[] columnas = shuffledIndices(size, base);

        int[][] tablero = new int[size][size];
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                int patron = pattern(filas[r], columnas[c], base);
                tablero[r][c] = numeros[patron];
            }
        }
        return tablero;
    }

    private int pattern(int row, int col, int base) {
        int size = base * base;
        return (base * (row % base) + row / base + col) % size;
    }

    private int[] shuffledRange(int start, int endInclusive) {
        List<Integer> lista = new ArrayList<>();
        for (int i = start; i <= endInclusive; i++) {
            lista.add(i);
        }
        Collections.shuffle(lista, random);
        int[] result = new int[lista.size()];
        for (int i = 0; i < lista.size(); i++) {
            result[i] = lista.get(i);
        }
        return result;
    }

    private int[] shuffledIndices(int size, int base) {
        List<Integer> grupos = new ArrayList<>();
        for (int i = 0; i < base; i++) {
            grupos.add(i);
        }
        Collections.shuffle(grupos, random);

        List<Integer> indices = new ArrayList<>();
        for (int grupo : grupos) {
            List<Integer> internos = new ArrayList<>();
            for (int i = 0; i < base; i++) {
                internos.add(i);
            }
            Collections.shuffle(internos, random);
            for (int interno : internos) {
                indices.add(grupo * base + interno);
            }
        }

        int[] result = new int[size];
        for (int i = 0; i < size; i++) {
            result[i] = indices.get(i);
        }
        return result;
    }
}
