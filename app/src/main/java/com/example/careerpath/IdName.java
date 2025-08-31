package com.example.careerpath;

import com.google.gson.annotations.SerializedName;

public class IdName {
    @SerializedName("id")
    public int id;
    @SerializedName("name")
    public String name;
    public IdName(){

    }

    public IdName(int id, String name){
        this.id = id;
        this.name = name;
    }

    @Override
    public String toString(){
        return name;
    }
}
