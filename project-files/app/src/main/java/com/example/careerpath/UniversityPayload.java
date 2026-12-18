package com.example.careerpath;

public class UniversityPayload {
    public String name;
    public String type;

    public String suburb;
    public String city;
    public String province;
    public int postal_code;
    public String website;

    public UniversityPayload(String name, String type, String suburb, String city, String province, int postal_code, String website) {
        this.name = name;
        this.type = type;

        this.suburb = suburb;
        this.city = city;
        this.province = province;
        this.postal_code = postal_code;
        this.website = website;
    }

    @Override
    public String toString(){
        return "UniversityPayload{name='" + name + "', type='" + type + "', suburb='" + suburb + "', city='" + city + "', province='" + province + "', postal_code='" + postal_code + "', website='" + website + "'}";

    }
}
