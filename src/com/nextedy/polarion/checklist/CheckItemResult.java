// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   CheckItemResult.java

package com.nextedy.polarion.checklist;


public final class CheckItemResult extends Enum
{

    private CheckItemResult(String s, int i, String ch, String label)
    {
        super(s, i);
        this.ch = ch;
        this.label = label;
    }

    public String getCharacter()
    {
        return ch;
    }

    public String getLabel()
    {
        return label;
    }

    public boolean equalsToString(String v)
    {
        return label.equals(v);
    }

    public boolean isChecked()
    {
        return CHECKED.ch.equals(ch) || CONDITIONAL.ch.equals(ch);
    }

    public static CheckItemResult parse(String str)
    {
        if(str != null && str.startsWith((new StringBuilder("[")).append(CHECKED.ch).append("]").toString()))
            return CHECKED;
        if(str != null && str.startsWith((new StringBuilder("[")).append(REJECTED.ch).append("]").toString()))
            return REJECTED;
        if(str != null && str.startsWith((new StringBuilder("[")).append(CONDITIONAL.ch).append("]").toString()))
            return CONDITIONAL;
        if(str != null && str.startsWith((new StringBuilder("[")).append(INFORMATION.ch).append("]").toString()))
            return INFORMATION;
        else
            return NONE;
    }

    public static CheckItemResult[] values()
    {
        CheckItemResult acheckitemresult[];
        int i;
        CheckItemResult acheckitemresult1[];
        System.arraycopy(acheckitemresult = ENUM$VALUES, 0, acheckitemresult1 = new CheckItemResult[i = acheckitemresult.length], 0, i);
        return acheckitemresult1;
    }

    public static CheckItemResult valueOf(String s)
    {
        return (CheckItemResult)Enum.valueOf(com/nextedy/polarion/checklist/CheckItemResult, s);
    }

    public static final CheckItemResult NONE;
    public static final CheckItemResult CHECKED;
    public static final CheckItemResult REJECTED;
    public static final CheckItemResult CONDITIONAL;
    public static final CheckItemResult INFORMATION;
    private String ch;
    private String label;
    private static final CheckItemResult ENUM$VALUES[];

    static 
    {
        NONE = new CheckItemResult("NONE", 0, "_", "None");
        CHECKED = new CheckItemResult("CHECKED", 1, "X", "Checked");
        REJECTED = new CheckItemResult("REJECTED", 2, "O", "Rejected");
        CONDITIONAL = new CheckItemResult("CONDITIONAL", 3, "+", "Conditional");
        INFORMATION = new CheckItemResult("INFORMATION", 4, "i", "Information");
        ENUM$VALUES = (new CheckItemResult[] {
            NONE, CHECKED, REJECTED, CONDITIONAL, INFORMATION
        });
    }
}
