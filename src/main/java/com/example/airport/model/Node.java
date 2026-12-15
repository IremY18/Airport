package com.example.airport.model;

import com.example.airport.Passenger;

public class Node {

    //The data carried by the node
    public Passenger passenger;
    //Reference pointing to the next node
    public Node next;

    public Node(Passenger passenger) {
        this.passenger = passenger;
        //The next node is null by default
        this.next = null;
    }
}
