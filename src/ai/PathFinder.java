package ai;

import java.util.ArrayList;

import entity.Entity;
import main.GamePanel;
import tile_interactive.InteractiveTile;

public class PathFinder {

    GamePanel gp;
    Node[][] node;
    ArrayList<Node> openList = new ArrayList<>();
    public ArrayList<Node> pathList = new ArrayList<>();
    Node startNode, goalNode, currentNode;
    boolean goalReached = false;
    int step = 0;

    public PathFinder(GamePanel gp) {
        this.gp = gp;
        instantiateNodes();
    }

    public void instantiateNodes() {

        node = new Node[gp.maxWorldCol][gp.maxWorldRow];

        int col = 0;
        int row = 0;

        while (col < gp.maxWorldCol && row < gp.maxWorldRow) {
            
            node[col][row] = new Node(col, row);

            col++;
            if (col == gp.maxWorldCol) {
                col = 0;
                row++;
            }
        }
    }
    public void resetNode() {
            
            int col = 0;
            int row = 0;
    
            while (col < gp.maxWorldCol && row < gp.maxWorldRow) {
                
                node[col][row].open = false;
                node[col][row].checked = false;
                node[col][row].solid = false;
                node[col][row].parent = null;
                node[col][row].gCost = 0;
                node[col][row].hCost = 0;
                node[col][row].fCost = 0;
    
                col++;
                if (col == gp.maxWorldCol) {
                    col = 0;
                    row++;
                }
            }
        openList.clear();
        pathList.clear();
        goalReached = false;
        step = 0;
    }
    public void setNodes(int startCol, int startRow, int goalCol, int goalRow, Entity entity) {

        resetNode();
        startNode = null;
        goalNode = null;

        if (!isInBounds(startCol, startRow) || !isInBounds(goalCol, goalRow) ||
                gp.currentMap < 0 || gp.currentMap >= gp.tileM.mapTileNum.length) {
            return;
        }

        startNode = node[startCol][startRow];
        currentNode = startNode;
        goalNode = node[goalCol][goalRow];
        openList.add(currentNode);

        int[][] mapTiles = gp.tileM.mapTileNum[gp.currentMap];
        for (int col = 0; col < node.length; col++) {
            for (int row = 0; row < node[col].length; row++) {
                int tileIndex = mapTiles[col][row];
                node[col][row].solid = tileIndex < 0 ||
                    tileIndex >= gp.tileM.tile.length ||
                    gp.tileM.tile[tileIndex] == null ||
                    gp.tileM.tile[tileIndex].collision;
            }
        }

        int map = gp.currentMap;
        if (map < gp.obj.length && gp.obj[map] != null) {
            for (Entity object : gp.obj[map]) {
                if (object != null && object.collision) {
                    markSolid(object);
                }
            }
        }

        if (map < gp.iTile.length && gp.iTile[map] != null) {
            for (Entity interactiveTile : gp.iTile[map]) {
                if (interactiveTile instanceof InteractiveTile &&
                        ((InteractiveTile) interactiveTile).destructible) {
                    markSolid(interactiveTile);
                }
            }
        }

        startNode.solid = false;
        startNode.gCost = 0;
        getCost(startNode);
    }

    private boolean isInBounds(int col, int row) {
        return col >= 0 && col < node.length && row >= 0 && row < node[col].length;
    }

    private void markSolid(Entity entity) {
        int left = entity.worldX + entity.solidArea.x;
        int top = entity.worldY + entity.solidArea.y;
        int right = left + entity.solidArea.width - 1;
        int bottom = top + entity.solidArea.height - 1;
        int firstCol = Math.max(0, left / gp.TileSize);
        int lastCol = Math.min(node.length - 1, right / gp.TileSize);
        int firstRow = Math.max(0, top / gp.TileSize);
        int lastRow = Math.min(node[0].length - 1, bottom / gp.TileSize);

        for (int col = firstCol; col <= lastCol; col++) {
            for (int row = firstRow; row <= lastRow; row++) {
                node[col][row].solid = true;
            }
        }
    }
    private void getCost(Node node) {
        int xDistance = Math.abs(node.col - goalNode.col);
        int yDistance = Math.abs(node.row - goalNode.row);
        node.hCost = xDistance + yDistance;
        node.fCost = node.gCost + node.hCost;
    }
    public boolean search() {
        if (startNode == null || goalNode == null) {
            return false;
        }
        if (startNode == goalNode) {
            return true;
        }

        int maxSteps = gp.maxWorldCol * gp.maxWorldRow;
        while (!openList.isEmpty() && step < maxSteps) {
            currentNode = getBestOpenNode();
            openList.remove(currentNode);
            currentNode.checked = true;

            if (currentNode == goalNode) {
                goalReached = true;
                trackThePath();
                return true;
            }

            int col = currentNode.col;
            int row = currentNode.row;

            // open the up node
            if(row - 1 >= 0) {
                openNode(node[col][row - 1]);
            }
            // open the down node
            if(row + 1 < gp.maxWorldRow) {
                openNode(node[col][row + 1]);
            }
            // open the left node
            if(col - 1 >= 0) {
                openNode(node[col - 1][row]);
            }
            // open the right node
            if(col + 1 < gp.maxWorldCol) {
                openNode(node[col + 1][row]);
            }

            step++;
        }

        return false;
    }

    private Node getBestOpenNode() {
        Node bestNode = openList.get(0);
        for (int i = 1; i < openList.size(); i++) {
            Node candidate = openList.get(i);
            if (candidate.fCost < bestNode.fCost ||
                    (candidate.fCost == bestNode.fCost && candidate.hCost < bestNode.hCost)) {
                bestNode = candidate;
            }
        }
        return bestNode;
    }

    public void openNode(Node node) {
        if (node.solid || node.checked) {
            return;
        }

        int tentativeGCost = currentNode.gCost + 1;
        if (!node.open || tentativeGCost < node.gCost) {
            node.parent = currentNode;
            node.gCost = tentativeGCost;
            getCost(node);
            if (!node.open) {
                node.open = true;
                openList.add(node);
            }
        }
    }
    public void trackThePath() {

        Node current = goalNode;

        while (current != startNode) {
            pathList.add(0, current);
            if (current.parent == null) {
                pathList.clear();
                goalReached = false;
                return;
            }
            current = current.parent;
        }
    }
}
