package com.example.springbootdemo.judge;

/** One entry of a Problem's paramsJson, e.g. {"name":"nums","type":"int[]"}. */
public record ParamDef(String name, String type) {}
