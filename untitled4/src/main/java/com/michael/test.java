package com.michael;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class test {
    public static void main(String[] args) {
        String a = "ABCDEFGHDWAEF";
        int length = a.length();
        HashMap<String, Integer> map = new HashMap<String, Integer>();
        for(int i = 0; i < length-1; i++) {
            System.out.println(a.substring(i,i+2));
            if(map.containsKey(a.substring(i,i+2))){
                map.replace(a.substring(i,i+2), map.get(a.substring(i,i+2))+1);
            }
            else{
                map.put(a.substring(i,i+2), 1);
            }
        }
        System.out.println(map);
        System.out.println(Collections.max(map.values()));
    }
}
