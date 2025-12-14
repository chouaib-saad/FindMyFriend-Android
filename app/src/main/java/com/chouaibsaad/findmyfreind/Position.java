package com.chouaibsaad.findmyfreind;

public class Position {
    public int idposition;
    public String numero, pseudo, latitude, longitude;

    public Position(String longitude, String latitude, String pseudo, String numero) {
        this.longitude = longitude;
        this.latitude = latitude;
        this.pseudo = pseudo;
        this.numero = numero;
    }

    public Position(int idposition, String pseudo, String numero, String longitude, String latitude) {
        this.idposition = idposition;
        this.pseudo = pseudo;
        this.numero = numero;
        this.longitude = longitude;
        this.latitude = latitude;
    }

    @Override
    public String toString() {
        return pseudo + " (" + latitude + ", " + longitude + ") - " + numero;
    }
}
