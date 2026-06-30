package org.example.models;

public class OTPconfig {
    public Long id;
    public int codeLength;
    public int lifetimeSeconds;

    public OTPconfig(int codeLength, int lifetimeSeconds) {
        this.codeLength = codeLength;
        this.lifetimeSeconds = lifetimeSeconds;
    }
}