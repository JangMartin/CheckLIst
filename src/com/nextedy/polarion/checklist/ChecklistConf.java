// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   ChecklistConf.java

package com.nextedy.polarion.checklist;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.nextedy.polarion.commons.util.Util;
import java.util.Properties;

public class ChecklistConf
{

    public ChecklistConf()
    {
        adminPermission = false;
        readonly = false;
        debug = false;
        conditional_enabled = false;
        searchAttempts = 30;
        checked_sign = "far fa-check-square";
        unchecked_sign = "far fa-minus-square";
        no_sign = "far fa-square";
        conditional_sign = "far fa-plus-square";
    }

    public String toJSON()
    {
        Gson gson = (new GsonBuilder()).setDateFormat("yyyy-MM-dd").create();
        return gson.toJson(this);
    }

    public void setup(Properties props)
    {
        checked_sign = Util.getConfigString(props, "nextedy.checklist.checked_sign", "far fa-check-square");
        unchecked_sign = Util.getConfigString(props, "nextedy.checklist.unchecked_sign", "far fa-minus-square");
        conditional_sign = Util.getConfigString(props, "nextedy.checklist.conditional_sign", "far fa-plus-square");
        no_sign = Util.getConfigString(props, "nextedy.checklist.no_sign", "far fa-square");
        debug = Util.getConfigBoolean(props, "nextedy.checklist.debug", false);
        searchAttempts = Util.getConfigInt(props, "nextedy.checklist.searchAttempts", 30);
        conditional_enabled = Util.getConfigBoolean(props, "nextedy.checklist.conditional_enabled", false);
    }

    public boolean adminPermission;
    public boolean readonly;
    public boolean debug;
    public boolean conditional_enabled;
    public int searchAttempts;
    public String checked_sign;
    public String unchecked_sign;
    public String no_sign;
    public String conditional_sign;
    public boolean allMandatory;
    public String templateUrl;
    public String project;
    public String checklist;
    public String document;
    public String workitem;
    public String testRun;
    public String plan;
}
