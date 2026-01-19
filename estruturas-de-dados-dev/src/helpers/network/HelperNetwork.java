package helpers.network;

import collections.graphs.classes.Network;

/**
 * Extension of Network with helper methods to access size and edge weights.
 */
public class HelperNetwork<T> extends Network<T> implements HelperNetworkADT<T> {

    /**
     * Returns the number of vertices in the network.
     *
     * @return number of vertices
     */
    @Override
    public int size() {
        return numVertices;
    }

    /**
     * Returns the weight of the edge between two vertex indices.
     *
     * @param index1 index of the first vertex
     * @param index2 index of the second vertex
     * @return edge weight, or POSITIVE_INFINITY if indices are invalid
     */
    @Override
    public double getEdgeWeight(int index1, int index2) {
        if (!indexIsValid(index1) || !indexIsValid(index2)) {
            return Double.POSITIVE_INFINITY;
        }

        return adjMatrix[index1][index2];
    }

    /**
     * Returns the weight of the edge between two vertices.
     *
     * @param v1 first vertex
     * @param v2 second vertex
     * @return edge weight between the vertices
     */
    @Override
    public double getEdgeWeight(T v1, T v2) {
        return getEdgeWeight(getIndex(v1), getIndex(v2));
    }


}
