package helpers.network;

import collections.graphs.adt.NetworkADT;

public interface HelperNetworkADT<T> extends NetworkADT<T> {

    /**
     * Returns the number of vertices in the network.
     *
     * @return number of vertices
     */
    int size();

    /**
     * Returns the weight of the edge between two vertex indices.
     *
     * @param index1 index of the first vertex
     * @param index2 index of the second vertex
     * @return edge weight or POSITIVE_INFINITY if invalid
     */
    double getEdgeWeight(int index1, int index2);

    /**
     * Returns the weight of the edge between two vertices.
     *
     * @param v1 first vertex
     * @param v2 second vertex
     * @return edge weight
     */
    double getEdgeWeight(T v1, T v2);
}