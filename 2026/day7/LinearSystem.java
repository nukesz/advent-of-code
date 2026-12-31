import java.util.*;

public class LinearSystem {

    private static final double EPS = 1e-12;

    private final List<String> variables = new ArrayList<>();
    private final Map<String, Integer> variableIndex = new HashMap<>();
    private final List<double[]> rows = new ArrayList<>();
    private final List<Double> rhs = new ArrayList<>();

    public record Solution(
        Map<String, Double> values,
        int rank,
        List<String> pivotVariables,
        List<String> freeVariables,
        boolean consistent
    ) {}

    public LinearSystem addVariables(String... names) {
        return addVariables(Arrays.asList(names));
    }

    public LinearSystem addVariables(Collection<String> names) {
        for (String name : names) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Variable name cannot be blank.");
            }
            if (variableIndex.containsKey(name)) {
                throw new IllegalArgumentException("Duplicate variable: " + name);
            }
            variableIndex.put(name, variables.size());
            variables.add(name);
            for (int i = 0; i < rows.size(); i++) {
                rows.set(i, Arrays.copyOf(rows.get(i), variables.size()));
            }
        }
        return this;
    }

    public EquationBuilder equation() {
        return new EquationBuilder();
    }

    public LinearSystem addEquation(Map<String, Double> terms, double constant) {
        double[] row = new double[variables.size()];
        for (Map.Entry<String, Double> entry : terms.entrySet()) {
            int idx = indexOfOrThrow(entry.getKey());
            row[idx] += entry.getValue();
        }
        rows.add(row);
        rhs.add(constant);
        return this;
    }

    public Solution solveRref() {
        int m = rows.size();
        int n = variables.size();
        if (n == 0) {
            throw new IllegalStateException("No variables defined.");
        }

        // Augmented matrix: m rows (equations) x (n + 1) columns (variables + rhs)
        double[][] aug = new double[m][n + 1];
        for (int i = 0; i < m; i++) {
            System.arraycopy(rows.get(i), 0, aug[i], 0, n);
            aug[i][n] = rhs.get(i);
        }

        int pivotRow = 0;
        List<Integer> pivotCols = new ArrayList<>();
        boolean[] isPivotCol = new boolean[n];

        for (int col = 0; col < n && pivotRow < m; col++) {
            int bestRow = pivotRow;
            double maxVal = Math.abs(aug[pivotRow][col]);
            for (int r = pivotRow + 1; r < m; r++) {
                double val = Math.abs(aug[r][col]);
                if (val > maxVal) {
                    maxVal = val;
                    bestRow = r;
                }
            }

            if (maxVal < EPS) {
                continue; // Free column
            }

            if (bestRow != pivotRow) {
                double[] tmp = aug[pivotRow];
                aug[pivotRow] = aug[bestRow];
                aug[bestRow] = tmp;
            }

            double pivot = aug[pivotRow][col];
            for (int k = col; k <= n; k++) {
                aug[pivotRow][k] /= pivot;
            }

            for (int r = 0; r < m; r++) {
                if (r == pivotRow) continue;
                double factor = aug[r][col];
                if (Math.abs(factor) < EPS) continue;
                for (int k = col; k <= n; k++) {
                    aug[r][k] -= factor * aug[pivotRow][k];
                }
            }

            pivotCols.add(col);
            isPivotCol[col] = true;
            pivotRow++;
        }

        boolean consistent = true;
        for (int r = pivotRow; r < m; r++) {
            boolean allZero = true;
            for (int c = 0; c < n; c++) {
                if (Math.abs(aug[r][c]) > EPS) {
                    allZero = false;
                    break;
                }
            }
            if (allZero && Math.abs(aug[r][n]) > EPS) {
                consistent = false;
                break;
            }
        }

        // Particular solution: free variables = 0.0, pivot variables = RREF rhs
        double[] x = new double[n];
        for (int i = 0; i < pivotCols.size(); i++) {
            int col = pivotCols.get(i);
            x[col] = aug[i][n];
        }

        Map<String, Double> values = new LinkedHashMap<>();
        List<String> pivotNames = new ArrayList<>();
        List<String> freeNames = new ArrayList<>();

        for (int c = 0; c < n; c++) {
            String name = variables.get(c);
            values.put(name, Math.abs(x[c]) < EPS ? 0.0 : x[c]);
            if (isPivotCol[c]) {
                pivotNames.add(name);
            } else {
                freeNames.add(name);
            }
        }

        return new Solution(values, pivotCols.size(), pivotNames, freeNames, consistent);
    }

    public int variableCount() {
        return variables.size();
    }

    public int equationCount() {
        return rows.size();
    }

    private int indexOfOrThrow(String name) {
        Integer idx = variableIndex.get(name);
        if (idx == null) {
            throw new IllegalArgumentException("Unknown variable: " + name);
        }
        return idx;
    }

    public final class EquationBuilder {
        private final double[] row = new double[variables.size()];

        public EquationBuilder term(String variable, double coefficient) {
            int idx = indexOfOrThrow(variable);
            row[idx] += coefficient;
            return this;
        }

        public LinearSystem equals(double constant) {
            rows.add(row);
            rhs.add(constant);
            return LinearSystem.this;
        }
    }
}