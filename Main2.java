import java.util.*;

class Node {
    int[][] state;
    Node parent;
    int depth;
    int cost;
    int heuristic;

    public Node(int[][] state, Node parent, int depth, int cost, int heuristic) {
        this.state = state;
        this.parent = parent;
        this.depth = depth;
        this.cost = cost;
        this.heuristic = heuristic;
    }

    public Node addChild(int[][] childState, int heuristic, int cost) {
        return new Node(childState, this, this.depth + 1, cost, heuristic);
    }

    public boolean isGoal(int[][] goalState) {
        return Arrays.deepEquals(this.state, goalState);
    }

    public List<int[][]> getPath() {
        List<int[][]> path = new ArrayList<>();
        Node node = this;
        while (node != null) {
            path.add(node.state);
            node = node.parent;
        }
        Collections.reverse(path);
        return path;
    }

    int[][] copyArray(int[][] array) {
        int[][] newArray = new int[array.length][];
        for (int i = 0; i < array.length; i++) {
            newArray[i] = array[i].clone();
        }
        return newArray;
    }

    public int calculateHeuristic(int[][] goalState, String heuristicType, boolean violateCondition) {
        int heuristic = 0;
        if (heuristicType.equals("h1")) {
            for (int i = 0; i < state.length; i++) {
                for (int j = 0; j < state[i].length; j++) {
                    if (state[i][j] != 0 && state[i][j] != goalState[i][j]) {
                        heuristic++;
                    }
                }
            }
        } else if (heuristicType.equals("h2")) {
            for (int i = 0; i < state.length; i++) {
                for (int j = 0; j < state[i].length; j++) {
                    if (state[i][j] != 0) {
                        for (int x = 0; x < goalState.length; x++) {
                            for (int y = 0; y < goalState[x].length; y++) {
                                if (state[i][j] == goalState[x][y]) {
                                    heuristic += Math.abs(i - x) + Math.abs(j - y);
                                }
                            }
                        }
                    }
                }
            }
        }
        if (violateCondition) {
            heuristic += 5; // Artificially inflate the heuristic
        }
        return heuristic;
    }
}

public class Main2 {
    public static void search(int[][] initialState, int[][] goalState, String algorithm, String heuristicType, boolean violateCondition) {
        PriorityQueue<Node> fringe = new PriorityQueue<>(Comparator.comparingInt(n -> (algorithm.equals("A*") ? n.cost + n.heuristic : n.heuristic)));
        Set<String> visited = new HashSet<>();
        Node root = new Node(initialState, null, 0, 0, 0);
        root.heuristic = root.calculateHeuristic(goalState, heuristicType, violateCondition);
        fringe.add(root);

        while (!fringe.isEmpty()) {
            Node currentNode = fringe.poll();

            if (currentNode.isGoal(goalState)) {
                List<int[][]> pathToSolution = currentNode.getPath();
                System.out.println("Solution Path:");
                for (int[][] state : pathToSolution) {
                    printState(state);
                    System.out.println();
                }
                System.out.println("Total Moves: " + (pathToSolution.size() - 1));
                return;
            }

            visited.add(Arrays.deepToString(currentNode.state));

            int zeroX = -1, zeroY = -1;
            for (int i = 0; i < currentNode.state.length; i++) {
                for (int j = 0; j < currentNode.state[i].length; j++) {
                    if (currentNode.state[i][j] == 0) {
                        zeroX = i;
                        zeroY = j;
                    }
                }
            }

            int[][] moves = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] move : moves) {
                int newX = zeroX + move[0];
                int newY = zeroY + move[1];
                if (newX >= 0 && newX < 3 && newY >= 0 && newY < 3) {
                    int[][] newState = currentNode.copyArray(currentNode.state);
                    newState[zeroX][zeroY] = newState[newX][newY];
                    newState[newX][newY] = 0;

                    if (!visited.contains(Arrays.deepToString(newState))) {
                        int heuristic = new Node(newState, null, 0, 0, 0).calculateHeuristic(goalState, heuristicType, violateCondition);
                        fringe.add(currentNode.addChild(newState, heuristic, currentNode.cost + 1));
                    }
                }
            }
        }

        System.out.println("No solution found.");
    }

    private static void printState(int[][] state) {
        for (int[] row : state) {
            for (int val : row) {
                System.out.print(val + " ");
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        int[][] initialState = {
            {0, 8, 4},
            {1, 5, 7},
            {6, 3, 2}
        };

        int[][] goalState = {
        	{7, 6, 1},
            {4, 8, 2},
            {3, 0, 5}
        };

        Scanner scanner = new Scanner(System.in);
        System.out.println("Choose the search algorithm:");
        System.out.println("1 - A*");
        System.out.println("2 - Greedy Search");
        int choice = scanner.nextInt();

        System.out.println("Choose the heuristic:");
        System.out.println("1 - Misplaced Tiles (h1)");
        System.out.println("2 - Manhattan Distance (h2)");
        int heuristicChoice = scanner.nextInt();
        String heuristic = (heuristicChoice == 1) ? "h1" : "h2";

        System.out.println("Violate h <= h* condition? (1 - Yes, 2 - No)");
        boolean violateCondition = scanner.nextInt() == 1;

        search(initialState, goalState, (choice == 1) ? "A*" : "Greedy", heuristic, violateCondition);
        scanner.close();
    }
}
