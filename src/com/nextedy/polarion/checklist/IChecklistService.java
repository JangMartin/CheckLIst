// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   IChecklistService.java

package com.nextedy.polarion.checklist;

import com.nextedy.polarion.checklist.baselines.BaselinesView;
import com.polarion.alm.shared.api.model.wi.WorkItem;
import com.polarion.alm.tracker.model.*;

// Referenced classes of package com.nextedy.polarion.checklist:
//            Checklist, ChecklistConf, DocumentChecklistView, ChecklistView

public interface IChecklistService
{

    public abstract Checklist parse(IWorkItem iworkitem, String s);

    public abstract Checklist parse(WorkItem workitem, String s);

    public abstract Checklist parse(IModule imodule, String s);

    public abstract Checklist parse(ITestRun itestrun, String s);

    public abstract Checklist parse(IPlan iplan, String s);

    public abstract void store(Checklist checklist, WorkItem workitem, String s);

    public abstract void store(Checklist checklist, IWorkItem iworkitem, String s);

    public abstract void store(Checklist checklist, IModule imodule, String s);

    public abstract void store(Checklist checklist, ITestRun itestrun, String s);

    public abstract void store(Checklist checklist, IPlan iplan, String s);

    public abstract void store(String s, IModule imodule, String s1);

    public abstract void store(String s, IWorkItem iworkitem, String s1);

    public abstract void store(String s, ITestRun itestrun, String s1);

    public abstract void store(String s, IPlan iplan, String s1);

    public abstract void reset(IWorkItem iworkitem, String s);

    public abstract void reset(WorkItem workitem, String s);

    public abstract void reset(IModule imodule, String s);

    public abstract void reset(ITestRun itestrun, String s);

    public abstract void reset(IPlan iplan, String s);

    public abstract void applyTempate(IWorkItem iworkitem, String s);

    public abstract void applyTempate(WorkItem workitem, String s);

    public abstract void applyTempate(IModule imodule, String s);

    public abstract void applyTempate(ITestRun itestrun, String s);

    public abstract void applyTempate(IPlan iplan, String s);

    public abstract ChecklistConf getChecklistConf(WorkItem workitem, String s);

    public abstract ChecklistConf getChecklistConf(IWorkItem iworkitem, String s);

    public abstract ChecklistConf getChecklistConf(IModule imodule, String s);

    public abstract ChecklistConf getChecklistConf(ITestRun itestrun, String s);

    public abstract ChecklistConf getChecklistConf(IPlan iplan, String s);

    public abstract String[] getChecklistsIdsForSummary(IWorkItem iworkitem);

    public abstract String[] getChecklistsIdsForSummary(IModule imodule);

    public abstract String[] getChecklistsIdsForSummary(ITestRun itestrun);

    public abstract String[] getChecklistsIdsForSummary(IPlan iplan);

    public abstract String[] getChecklistsIdsForTypeChanges(IWorkItem iworkitem);

    public abstract DocumentChecklistView getDocumentChecklistView();

    public abstract ChecklistView getChecklistView();

    public abstract BaselinesView getDocumentBaselinesView();
}
