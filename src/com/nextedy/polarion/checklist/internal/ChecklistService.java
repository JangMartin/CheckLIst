// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   ChecklistService.java

package com.nextedy.polarion.checklist.internal;

import com.nextedy.polarion.checklist.*;
import com.nextedy.polarion.checklist.baselines.BaselinesView;
import com.nextedy.polarion.commons.util.Util;
import com.polarion.alm.shared.api.model.wi.WorkItem;
import com.polarion.alm.tracker.IModuleManager;
import com.polarion.alm.tracker.ITrackerService;
import com.polarion.alm.tracker.importer.docanalysis.rules.InvalidArgumentException;
import com.polarion.alm.tracker.model.*;
import com.polarion.core.util.types.Text;
import com.polarion.platform.core.IPlatform;
import com.polarion.platform.core.PlatformContext;
import com.polarion.platform.persistence.IEnumOption;
import com.polarion.platform.persistence.model.IPObject;
import com.polarion.platform.persistence.model.IPObjectPermissions;
import com.polarion.platform.security.ISecurityService;
import com.polarion.subterra.base.data.identification.ILocalId;
import com.polarion.subterra.base.location.ILocation;
import com.polarion.subterra.base.location.Location;
import java.util.Collection;
import java.util.Properties;

public class ChecklistService
    implements IChecklistService
{
    private class IdProject
    {

        public ITrackerProject getTrackerProject(ITrackerProject defaulProject)
        {
            if(project != null)
                return defaulProject.getTrackerService().getTrackerProject(project);
            else
                return defaulProject;
        }

        public String getProjectId(String defaulProject)
        {
            if(project != null)
                return project;
            else
                return defaulProject;
        }

        public IWorkItem getWorkItem(ITrackerProject defualtProject)
        {
            return getTrackerProject(defualtProject).getWorkItem(id);
        }

        public IModule getModule(ITrackerProject defualtProject)
        {
            return defualtProject.getTrackerService().getModuleManager().getModule(getTrackerProject(defualtProject), Location.getLocation(id));
        }

        public String id;
        public String project;
        final ChecklistService this$0;

        private IdProject()
        {
            this$0 = ChecklistService.this;
            super();
        }

        IdProject(IdProject idproject)
        {
            this();
        }
    }


    public ChecklistService()
    {
    }

    private Checklist parse(Checklist checklist, String content, boolean template)
    {
        ChecklistItem item = null;
        boolean merged = false;
        if(content != null)
        {
            String lines[] = content.split("\n");
            for(int i = 0; i < lines.length; i++)
            {
                String line = lines[i].trim();
                if(line.length() > 0)
                    if(line.startsWith("/"))
                    {
                        if(item != null && !merged)
                            parseDescription(line, item);
                    } else
                    if(!line.startsWith(">") || item == null || !parseNote(line, item))
                    {
                        ChecklistItem tempItem = parseLine(line);
                        tempItem.fromTemplate = template;
                        if(tempItem.id == null)
                            tempItem.id = String.valueOf(i);
                        item = checklist.mergeItemIn(tempItem);
                        merged = !item.equals(tempItem);
                    }
            }

        }
        return checklist;
    }

    private boolean parseNote(String line, ChecklistItem item)
    {
        String nText = line.substring(line.indexOf(">") + 1);
        item.note = item.note != null ? (new StringBuilder(String.valueOf(item.note))).append("\n").append(nText).toString() : nText;
        return true;
    }

    private boolean parseDescription(String line, ChecklistItem item)
    {
        String nText = line.substring(line.indexOf("/") + 1);
        item.description = item.description != null ? (new StringBuilder(String.valueOf(item.description))).append("\n").append(nText).toString() : nText;
        return true;
    }

    private ChecklistItem parseLine(String line)
    {
        String lineParts[] = line.split("\t");
        ChecklistItem item;
        if(lineParts.length < 2)
        {
            item = new ChecklistItem(line);
            return item;
        }
        item = new ChecklistItem(lineParts[1]);
        item.setResult(CheckItemResult.parse(lineParts[0]));
        if(lineParts[0].endsWith("!"))
            item.mandatory = true;
        return item;
    }

    public Checklist parse(IWorkItem workItem, String field)
    {
        if(field == null || field.trim().length() == 0)
            throw new InvalidArgumentException("Field ID is null or empty");
        Properties props = Util.getContextProperties(workItem.getProjectId());
        Checklist checklist = new Checklist(getSummaryMessageFormat(workItem, field, props));
        IdProject templateId = getWorkitemTemplateId(workItem, field, props);
        String strMerge = Util.getTypedStateConfigString(props, "nextedy.checklist._TYPEID._FIELDID._STATUS.mergeTemplate", getControlType(workItem, field, props), workItem.getStatus().getId(), field, "true");
        boolean merge = Boolean.parseBoolean(strMerge);
        if(workItem.getResolution() != null)
        {
            boolean mergeResolved = Util.getTypedConfigBoolean(props, "nextedy.checklist._TYPEID._FIELDID.mergeTemplateResolved", getControlType(workItem, field, props), field, false);
            if(!mergeResolved)
                merge = false;
        }
        if(merge && templateId != null && !templateId.id.equals(workItem.getId()))
        {
            IWorkItem template = templateId.getWorkItem(workItem.getProject());
            if(template != null && !template.isUnresolvable())
            {
                Text tcontent = (Text)template.getValue(field);
                if(tcontent != null)
                    parse(checklist, tcontent.getContent(), true);
            }
        }
        Text content = (Text)workItem.getValue(field);
        if(content != null)
            parse(checklist, content.getContent(), false);
        return checklist;
    }

    public Checklist parse(WorkItem workItem, String field)
    {
        return parse(workItem.getOldApi(), field);
    }

    private IdProject getWorkitemTemplateId(IWorkItem workItem, String field, Properties props)
    {
        String templateHolder = Util.getTypedConfigString(props, "nextedy.checklist._TYPEID._FIELDID.workItemTemplateHolder", getControlType(workItem, field, props), field, null);
        if(templateHolder != null)
        {
            Object template = workItem.getValue(templateHolder);
            if(template instanceof String)
                return getIdProject((String)template);
        }
        String id = Util.getTypedConfigString(props, "nextedy.checklist._TYPEID._FIELDID.workItemTemplateId", getControlType(workItem, field, props), field, workItem.getType().getProperty("templateWorkItem"));
        if(id != null && id.trim().length() > 0)
            return getIdProject(id);
        else
            return null;
    }

    private IdProject getDocumentTemplateId(IModule document, String field, Properties props)
    {
        String templateHolder = Util.getTypedConfigString(props, "nextedy.checklist._TYPEID._FIELDID.documentTemplateHolder", getControlType(document, field, props), field, null);
        if(templateHolder != null)
        {
            Object template = document.getValue(templateHolder);
            if(template instanceof String)
                return getIdProject((String)template);
        }
        String id = Util.getTypedConfigString(props, "nextedy.checklist._TYPEID._FIELDID.documentTemplateId", getControlType(document, field, props), field, document.getType().getProperty("templateWorkItem"));
        if(id != null && id.trim().length() > 0)
            return getIdProject(id);
        else
            return null;
    }

    private ITestRun getTestRunTemplate(ITestRun testRun, String field, Properties props)
    {
        ITestRun t = testRun.getTemplate();
        if(t != null && t.isUnresolvable())
            t = null;
        return t;
    }

    private IPlan getPlanTemplate(IPlan plan, String field, Properties props)
    {
        IPlan t = plan.getTemplate();
        if(t != null && t.isUnresolvable())
            t = null;
        return t;
    }

    public ChecklistConf getChecklistConf(WorkItem workItem, String field)
    {
        return getChecklistConf(workItem.getOldApi(), field);
    }

    public ChecklistConf getChecklistConf(IWorkItem workItem, String field)
    {
        if(field == null || field.trim().length() == 0)
            throw new InvalidArgumentException("Field ID is null or empty");
        ChecklistConf conf = new ChecklistConf();
        Properties props = Util.getContextProperties(workItem.getProjectId());
        conf.setup(props);
        conf.readonly = !ChecklistProduct.getInstance().isCurrentUserAuthorized();
        conf.adminPermission = !conf.readonly && hasAdminPermission(props, workItem, field);
        conf.allMandatory = Util.getTypedConfigBoolean(props, "nextedy.checklist._TYPEID._FIELDID.allMandatory", getControlType(workItem, field, props), field, false);
        IdProject templateId = getWorkitemTemplateId(workItem, field, props);
        if(templateId != null)
            conf.templateUrl = (new StringBuilder("/polarion/redirect/project/")).append(templateId.getProjectId(workItem.getProjectId())).append("/workitem?id=").append(templateId.id).toString();
        conf.project = workItem.getProjectId();
        conf.workitem = workItem.getId();
        conf.checklist = field;
        return conf;
    }

    private boolean hasAdminPermission(Properties props, IWorkItem workItem, String field)
    {
        String type = getControlType(workItem, field, props);
        String status = workItem.getStatus() == null ? "_NONE_" : workItem.getStatus().getId();
        return _hasAdminPermission(props, workItem, field, type, status, "");
    }

    private boolean hasAdminPermission(Properties props, ITestRun testRun, String field)
    {
        String type = getControlType(testRun, field, props);
        String status = testRun.getStatus() == null ? "_NONE_" : testRun.getStatus().getId();
        return _hasAdminPermission(props, testRun, field, type, status, ".testrun");
    }

    private boolean hasAdminPermission(Properties props, IPlan plan, String field)
    {
        String type = getControlType(plan, field, props);
        String status = plan.getStatus() == null ? "_NONE_" : plan.getStatus().getId();
        return _hasAdminPermission(props, plan, field, type, status, ".plan");
    }

    private boolean _hasAdminPermission(Properties props, IPObject o, String field, String type, String status, String prefix)
    {
        String adminRoles = Util.getTypedStateConfigString(props, (new StringBuilder("nextedy.checklist")).append(prefix).append("._TYPEID._FIELDID._STATUS.adminPermission").toString(), type, status, field, "@all");
        if(adminRoles == null || adminRoles.trim().length() == 0 || adminRoles.equals("@all"))
            return true;
        if(adminRoles.equals("@none"))
            return false;
        String roles[] = adminRoles.split(",");
        Collection cRoles = securityService.getRolesForUser(securityService.getCurrentUser(), o.getContextId());
        for(int i = 0; i < roles.length; i++)
        {
            String role = roles[i];
            if(cRoles.contains(role))
                return true;
        }

        return false;
    }

    public void store(Checklist checklist, WorkItem workItem, String field)
    {
        store(checklist, workItem.getOldApi(), field);
    }

    public void reset(WorkItem workItem, String field)
    {
        reset(workItem.getOldApi(), field);
    }

    public void reset(IWorkItem workItem, String field)
    {
        if(field == null || field.trim().length() == 0)
            throw new InvalidArgumentException("Field ID is null or empty");
        Properties props = Util.getContextProperties(workItem.getProjectId());
        Checklist checklist = new Checklist(getSummaryMessageFormat(workItem, field, props));
        IdProject templateId = getWorkitemTemplateId(workItem, field, props);
        if(templateId != null && !templateId.id.equals(workItem.getId()))
        {
            IWorkItem template = templateId.getWorkItem(workItem.getProject());
            if(template != null && !template.isUnresolvable())
            {
                Text tcontent = (Text)template.getValue(field);
                if(tcontent != null)
                    parse(checklist, tcontent.getContent(), true);
            }
        }
        workItem.setValue(field, checklist.toText());
    }

    private IdProject getIdProject(String id)
    {
        IdProject idProject = new IdProject(null);
        idProject.id = id;
        if(id.contains(":"))
        {
            String ref[] = id.split(":");
            idProject.project = ref[0];
            idProject.id = ref[1];
        }
        return idProject;
    }

    private String[] _getChecklistsIdsForSummary(String type, String projectId, String prefix)
    {
        Properties props = Util.getContextProperties(projectId);
        if(type == null)
            return new String[0];
        String tid = Util.getTypedConfigString(props, (new StringBuilder("nextedy.checklist.")).append(prefix).append("_TYPEID.checklistsIdsForSummary").toString(), type, "_NONE_", "");
        if(tid == null || tid.trim().length() == 0)
            return new String[0];
        else
            return tid.split(",");
    }

    public String[] getChecklistsIdsForSummary(IWorkItem workItem)
    {
        String type = null;
        if(workItem.getType() != null)
            type = workItem.getType().getId();
        return _getChecklistsIdsForSummary(type, workItem.getProjectId(), "");
    }

    public String[] getChecklistsIdsForTypeChanges(IWorkItem workItem)
    {
        String type = null;
        if(workItem.getType() != null)
            type = workItem.getType().getId();
        Properties props = Util.getContextProperties(workItem.getProjectId());
        if(type == null)
            return new String[0];
        String tid = Util.getTypedConfigString(props, "nextedy.checklist._TYPEID.checklistsIdsForTypeChanges", type, "_NONE_", "");
        if(tid == null || tid.trim().length() == 0)
            return new String[0];
        else
            return tid.split(",");
    }

    public String[] getChecklistsIdsForSummary(IModule module)
    {
        String type = null;
        if(module.getType() != null)
            type = module.getType().getId();
        return _getChecklistsIdsForSummary(type, module.getProjectId(), ".document");
    }

    public String[] getChecklistsIdsForSummary(ITestRun testRun)
    {
        String type = null;
        if(testRun.getTemplate() != null)
            type = testRun.getTemplate().getId();
        return _getChecklistsIdsForSummary(type, testRun.getProjectId(), ".testrun");
    }

    public String[] getChecklistsIdsForSummary(IPlan plan)
    {
        String type = null;
        if(plan.getTemplate() != null)
            type = plan.getTemplate().getId();
        return _getChecklistsIdsForSummary(type, plan.getProjectId(), ".plan");
    }

    private String textToString(Object val)
    {
        if(val == null)
            return null;
        if(val instanceof Text)
            return ((Text)val).getContent();
        else
            throw new IllegalArgumentException("Custom field is not of type: Plain Text");
    }

    public Checklist parse(IModule module, String field)
    {
        if(field == null || field.trim().length() == 0)
            throw new InvalidArgumentException("Field ID is null or empty");
        Properties props = Util.getContextProperties(module.getProjectId());
        Checklist checklist = new Checklist(getSummaryMessageFormat(module, field, props));
        IdProject templateId = getDocumentTemplateId(module, field, props);
        String type = getControlType(module, field, props);
        String status = module.getStatus() == null ? "_NONE_" : module.getStatus().getId();
        String strMerge = Util.getTypedStateConfigString(props, "nextedy.checklist._TYPEID._FIELDID._STATUS.mergeTemplate", type, status, field, "true");
        boolean merge = Boolean.parseBoolean(strMerge);
        if(merge && templateId != null && !templateId.id.equals(module.getModuleLocation().removeRevision().getLocationPath()))
        {
            IModule template = templateId.getModule(module.getProject());
            if(template != null && !template.isUnresolvable())
            {
                String tcontent = textToString(template.getValue(field));
                if(tcontent != null)
                    parse(checklist, tcontent, true);
            }
        }
        String content = textToString(module.getValue(field));
        if(content != null)
            parse(checklist, content, false);
        return checklist;
    }

    public Checklist parse(ITestRun testRun, String field)
    {
        if(field == null || field.trim().length() == 0)
            throw new InvalidArgumentException("Field ID is null or empty");
        Properties props = Util.getContextProperties(testRun.getProjectId());
        Checklist checklist = new Checklist(getSummaryMessageFormat(testRun, field, props));
        ITestRun template = getTestRunTemplate(testRun, field, props);
        String type = getControlType(testRun, field, props);
        String status = testRun.getStatus() == null ? "_NONE_" : testRun.getStatus().getId();
        String strMerge = Util.getTypedStateConfigString(props, "nextedy.checklist.testrun._TYPEID._FIELDID._STATUS.mergeTemplate", type, status, field, "true");
        boolean merge = Boolean.parseBoolean(strMerge);
        if(merge && template != null && !template.getId().equals(testRun.getId()))
        {
            String tcontent = textToString(template.getValue(field));
            if(tcontent != null)
                parse(checklist, tcontent, true);
        }
        String content = textToString(testRun.getValue(field));
        if(content != null)
            parse(checklist, content, false);
        return checklist;
    }

    public Checklist parse(IPlan plan, String field)
    {
        if(field == null || field.trim().length() == 0)
            throw new InvalidArgumentException("Field ID is null or empty");
        Properties props = Util.getContextProperties(plan.getProjectId());
        Checklist checklist = new Checklist(getSummaryMessageFormat(plan, field, props));
        IPlan template = getPlanTemplate(plan, field, props);
        String type = getControlType(plan, field, props);
        String status = plan.getStatus() == null ? "_NONE_" : plan.getStatus().getId();
        String strMerge = Util.getTypedStateConfigString(props, "nextedy.checklist.plan._TYPEID._FIELDID._STATUS.mergeTemplate", type, status, field, "true");
        boolean merge = Boolean.parseBoolean(strMerge);
        if(merge && template != null && !template.getId().equals(plan.getId()))
        {
            String tcontent = textToString(template.getValue(field));
            if(tcontent != null)
                parse(checklist, tcontent, true);
        }
        String content = textToString(plan.getValue(field));
        if(content != null)
            parse(checklist, content, false);
        return checklist;
    }

    public void store(Checklist checklist, IModule module, String field)
    {
        _store(checklist.toText(), module, field);
    }

    public void store(Checklist checklist, IWorkItem workItem, String field)
    {
        _store(checklist.toText(), workItem, field);
    }

    public void store(Checklist checklist, ITestRun testRun, String field)
    {
        _store(checklist.toText(), testRun, field);
    }

    public void store(Checklist checklist, IPlan plan, String field)
    {
        _store(checklist.toText(), plan, field);
    }

    public void store(String data, IModule module, String field)
    {
        _store(data, module, field);
    }

    public void store(String data, ITestRun testRun, String field)
    {
        _store(data, testRun, field);
    }

    public void store(String data, IPlan plan, String field)
    {
        _store(data, plan, field);
    }

    private void _store(String data, IPObject o, String field)
    {
        Text text = Text.plain(data);
        _store(text, o, field);
    }

    private void _store(Text text, IPObject o, String field)
    {
        o.setValue(field, text);
        o.save();
    }

    public void reset(IModule module, String field)
    {
        if(field == null || field.trim().length() == 0)
            throw new InvalidArgumentException("Field ID is null or empty");
        Properties props = Util.getContextProperties(module.getProjectId());
        Checklist checklist = new Checklist(getSummaryMessageFormat(module, field, props));
        IdProject templateId = getDocumentTemplateId(module, field, props);
        if(templateId != null && !templateId.id.equals(module.getId()))
        {
            IModule template = templateId.getModule(module.getProject());
            if(template != null && !template.isUnresolvable())
            {
                Text tcontent = (Text)template.getValue(field);
                if(tcontent != null)
                    parse(checklist, tcontent.getContent(), true);
            }
        }
        module.setValue(field, checklist.toText());
    }

    public void reset(ITestRun testRun, String field)
    {
        if(field == null || field.trim().length() == 0)
            throw new InvalidArgumentException("Field ID is null or empty");
        Properties props = Util.getContextProperties(testRun.getProjectId());
        Checklist checklist = new Checklist(getSummaryMessageFormat(testRun, field, props));
        ITestRun template = getTestRunTemplate(testRun, field, props);
        if(template != null && !template.getId().equals(testRun.getId()))
        {
            Text tcontent = (Text)template.getValue(field);
            if(tcontent != null)
                parse(checklist, tcontent.getContent(), true);
        }
        testRun.setValue(field, checklist.toText());
    }

    public void reset(IPlan plan, String field)
    {
        if(field == null || field.trim().length() == 0)
            throw new InvalidArgumentException("Field ID is null or empty");
        Properties props = Util.getContextProperties(plan.getProjectId());
        Checklist checklist = new Checklist(getSummaryMessageFormat(plan, field, props));
        IPlan template = getPlanTemplate(plan, field, props);
        if(template != null && !template.getId().equals(plan.getId()))
        {
            Text tcontent = (Text)template.getValue(field);
            if(tcontent != null)
                parse(checklist, tcontent.getContent(), true);
        }
        plan.setValue(field, checklist.toText());
    }

    public ChecklistConf getChecklistConf(IModule module, String field)
    {
        if(field == null || field.trim().length() == 0)
            throw new InvalidArgumentException("Field ID is null or empty");
        ChecklistConf conf = new ChecklistConf();
        Properties props = Util.getContextProperties(module.getProjectId());
        conf.setup(props);
        conf.readonly = !module.can().modify() || !ChecklistProduct.getInstance().isCurrentUserAuthorized();
        if(!conf.readonly)
            conf.adminPermission = hasAdminPermission(props, module, field);
        conf.allMandatory = Util.getTypedConfigBoolean(props, "nextedy.checklist._TYPEID._FIELDID.allMandatory", getControlType(module, field, props), field, false);
        IdProject templateId = getDocumentTemplateId(module, field, props);
        String mid = module.getModuleLocation().removeRevision().getLocationPath();
        if(templateId != null && templateId.id.equals(mid))
            conf.adminPermission = true;
        conf.checklist = field;
        conf.project = module.getProjectId();
        conf.document = mid;
        if(templateId != null)
            conf.templateUrl = (new StringBuilder("/polarion/redirect/project/")).append(templateId.getProjectId(module.getProjectId())).append("/wiki/").append(templateId.id).toString();
        return conf;
    }

    public ChecklistConf getChecklistConf(ITestRun testRun, String field)
    {
        if(field == null || field.trim().length() == 0)
            throw new InvalidArgumentException("Field ID is null or empty");
        ChecklistConf conf = new ChecklistConf();
        Properties props = Util.getContextProperties(testRun.getProjectId());
        conf.setup(props);
        conf.readonly = !testRun.can().modify() || !ChecklistProduct.getInstance().isCurrentUserAuthorized();
        if(!conf.readonly)
            conf.adminPermission = hasAdminPermission(props, testRun, field);
        conf.allMandatory = Util.getTypedConfigBoolean(props, "nextedy.checklist.testrun._TYPEID._FIELDID.allMandatory", getControlType(testRun, field, props), field, false);
        ITestRun template = getTestRunTemplate(testRun, field, props);
        if(template != null && template.getId().equals(testRun.getId()))
            conf.adminPermission = true;
        conf.checklist = field;
        conf.project = testRun.getProjectId();
        conf.testRun = testRun.getId();
        if(template != null)
            conf.templateUrl = (new StringBuilder("/polarion/redirect/project/")).append(template.getProjectId()).append("/testrun?id=").append(template.getId()).toString();
        return conf;
    }

    public ChecklistConf getChecklistConf(IPlan plan, String field)
    {
        if(field == null || field.trim().length() == 0)
            throw new InvalidArgumentException("Field ID is null or empty");
        ChecklistConf conf = new ChecklistConf();
        Properties props = Util.getContextProperties(plan.getProjectId());
        conf.setup(props);
        conf.readonly = !plan.can().modify() || !ChecklistProduct.getInstance().isCurrentUserAuthorized();
        if(!conf.readonly)
            conf.adminPermission = hasAdminPermission(props, plan, field);
        conf.allMandatory = Util.getTypedConfigBoolean(props, "nextedy.checklist.plan._TYPEID._FIELDID.allMandatory", getControlType(plan, field, props), field, false);
        IPlan template = getPlanTemplate(plan, field, props);
        if(template != null && template.getId().equals(plan.getId()))
            conf.adminPermission = true;
        conf.checklist = field;
        conf.project = plan.getProjectId();
        conf.plan = plan.getId();
        if(template != null)
            conf.templateUrl = (new StringBuilder("/polarion/redirect/project/")).append(template.getProjectId()).append("/plan?id=").append(template.getId()).toString();
        return conf;
    }

    private boolean hasAdminPermission(Properties props, IModule module, String field)
    {
        String type = getControlType(module, field, props);
        String status = module.getStatus() == null ? "_NONE_" : module.getStatus().getId();
        String adminRoles = Util.getTypedStateConfigString(props, "nextedy.checklist._TYPEID._FIELDID._STATUS.adminPermission", type, status, field, "@all");
        if(adminRoles == null || adminRoles.trim().length() == 0 || adminRoles.equals("@all"))
            return true;
        if(adminRoles.equals("@none"))
            return false;
        String roles[] = adminRoles.split(",");
        Collection cRoles = securityService.getRolesForUser(securityService.getCurrentUser(), module.getContextId());
        for(int i = 0; i < roles.length; i++)
        {
            String role = roles[i];
            if(cRoles.contains(role))
                return true;
        }

        return false;
    }

    public DocumentChecklistView getDocumentChecklistView()
    {
        return new DocumentChecklistView(this);
    }

    public ChecklistView getChecklistView()
    {
        return new ChecklistView(this);
    }

    public void applyTempate(IModule module, String field)
    {
        if(field == null || field.trim().length() == 0)
        {
            throw new InvalidArgumentException("Field ID is null or empty");
        } else
        {
            store(parse(module, field), module, field);
            return;
        }
    }

    public void applyTempate(ITestRun testRun, String field)
    {
        if(field == null || field.trim().length() == 0)
        {
            throw new InvalidArgumentException("Field ID is null or empty");
        } else
        {
            store(parse(testRun, field), testRun, field);
            return;
        }
    }

    public void applyTempate(IPlan plan, String field)
    {
        if(field == null || field.trim().length() == 0)
        {
            throw new InvalidArgumentException("Field ID is null or empty");
        } else
        {
            store(parse(plan, field), plan, field);
            return;
        }
    }

    public void applyTempate(IWorkItem workItem, String field)
    {
        if(field == null || field.trim().length() == 0)
        {
            throw new InvalidArgumentException("Field ID is null or empty");
        } else
        {
            store(parse(workItem, field), workItem, field);
            return;
        }
    }

    public void applyTempate(WorkItem workItem, String field)
    {
        applyTempate(workItem.getOldApi(), field);
    }

    public BaselinesView getDocumentBaselinesView()
    {
        return new BaselinesView(this);
    }

    public void store(String data, IWorkItem workItem, String field)
    {
        Text text = Text.plain(data);
        workItem.setValue(field, text);
        workItem.save();
    }

    private String getControlType(IWorkItem workItem, String checklist, Properties props)
    {
        String typeId = workItem.getType() == null ? "_NONE_" : workItem.getType().getId();
        if(checklist == null)
            checklist = "_NONE_";
        String controlField = Util.getTypedConfigString(props, "nextedy.checklist.workitem._TYPEID._FIELDID.controlField", typeId, checklist, "type");
        if(controlField == null || controlField.trim().length() == 0 || controlField.equals("type"))
            return typeId;
        Object controlValue = workItem.getValue(controlField);
        boolean fallBackToDefaultControlFieldValue = Util.getConfigBoolean(props, "nextedy.checklist.fallBackToDefaultControlFieldValue", true);
        if(fallBackToDefaultControlFieldValue && controlValue == null)
            return typeId;
        else
            return getControlTypeString(controlValue);
    }

    private String getControlType(IModule module, String checklist, Properties props)
    {
        String typeId = module.getType() == null ? "_NONE_" : module.getType().getId();
        if(checklist == null)
            checklist = "_NONE_";
        String controlField = Util.getTypedConfigString(props, "nextedy.checklist.document._TYPEID._FIELDID.controlField", typeId, checklist, "type");
        if(controlField == null || controlField.trim().length() == 0 || controlField.equals("type"))
            return typeId;
        Object controlValue = module.getValue(controlField);
        boolean fallBackToDefaultControlFieldValue = Util.getConfigBoolean(props, "nextedy.checklist.fallBackToDefaultControlFieldValue", true);
        if(fallBackToDefaultControlFieldValue && controlValue == null)
            return typeId;
        else
            return getControlTypeString(controlValue);
    }

    private String getControlType(ITestRun o, String checklist, Properties props)
    {
        if(checklist == null)
            checklist = "_NONE_";
        ITestRun template = o.getTemplate();
        String typeId = "_NONE_";
        if(template != null)
            typeId = template.getId();
        String controlField = Util.getTypedConfigString(props, "nextedy.checklist.testrun._TYPEID._FIELDID.controlField", typeId, checklist, "type");
        if(controlField == null || controlField.trim().length() == 0 || controlField.equals("template"))
            return typeId;
        Object controlValue = o.getValue(controlField);
        boolean fallBackToDefaultControlFieldValue = Util.getConfigBoolean(props, "nextedy.checklist.fallBackToDefaultControlFieldValue", true);
        if(fallBackToDefaultControlFieldValue && controlValue == null)
            return typeId;
        else
            return getControlTypeString(controlValue);
    }

    private String getControlType(IPlan o, String checklist, Properties props)
    {
        if(checklist == null)
            checklist = "_NONE_";
        IPlan template = o.getTemplate();
        String typeId = "_NONE_";
        if(template != null)
            typeId = template.getId();
        String controlField = Util.getTypedConfigString(props, "nextedy.checklist.plan._TYPEID._FIELDID.controlField", typeId, checklist, "type");
        if(controlField == null || controlField.trim().length() == 0 || controlField.equals("template"))
            return typeId;
        Object controlValue = o.getValue(controlField);
        boolean fallBackToDefaultControlFieldValue = Util.getConfigBoolean(props, "nextedy.checklist.fallBackToDefaultControlFieldValue", true);
        if(fallBackToDefaultControlFieldValue && controlValue == null)
            return typeId;
        else
            return getControlTypeString(controlValue);
    }

    private String getControlTypeString(Object value)
    {
        if(value == null)
            return "_NONE_";
        String val = "";
        if(value instanceof IEnumOption)
            val = ((IEnumOption)value).getId();
        else
        if(value instanceof IPObject)
            val = ((IPObject)value).getLocalId().getObjectName();
        else
            val = value.toString();
        return val.replaceAll(" ", "");
    }

    public String getSummaryMessageFormat(IModule module, String field, Properties props)
    {
        return Util.getTypedConfigString(props, "nextedy.checklist._TYPEID._FIELDID.summaryMessage", getControlType(module, field, props), field, "{checked} / {all} ( unchecked: {unchecked} / {uncheckedMandatory} mandatory)");
    }

    public String getSummaryMessageFormat(IWorkItem workItem, String field, Properties props)
    {
        return Util.getTypedConfigString(props, "nextedy.checklist._TYPEID._FIELDID.summaryMessage", getControlType(workItem, field, props), field, "{checked} / {all} ( unchecked: {unchecked} / {uncheckedMandatory} mandatory)");
    }

    public String getSummaryMessageFormat(ITestRun testRun, String field, Properties props)
    {
        return Util.getTypedConfigString(props, "nextedy.checklist.testrun._TYPEID._FIELDID.summaryMessage", getControlType(testRun, field, props), field, "{checked} / {all} ( unchecked: {unchecked} / {uncheckedMandatory} mandatory)");
    }

    public String getSummaryMessageFormat(IPlan plan, String field, Properties props)
    {
        getPlanTemplate(plan, field, props);
        return Util.getTypedConfigString(props, "nextedy.checklist.plan._TYPEID._FIELDID.summaryMessage", getControlType(plan, field, props), field, "{checked} / {all} ( unchecked: {unchecked} / {uncheckedMandatory} mandatory)");
    }

    protected static ITrackerService trackerService = (ITrackerService)PlatformContext.getPlatform().lookupService(com/polarion/alm/tracker/ITrackerService);
    protected static ISecurityService securityService = (ISecurityService)PlatformContext.getPlatform().lookupService(com/polarion/platform/security/ISecurityService);

}
