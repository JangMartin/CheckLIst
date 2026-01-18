// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   DocumentChecklistView.java

package com.nextedy.polarion.checklist;

import com.nextedy.license.License;
import com.nextedy.polarion.commons.util.LogFactory;
import com.nextedy.polarion.commons.util.Util;
import com.polarion.alm.tracker.ITrackerService;
import com.polarion.alm.tracker.model.*;
import com.polarion.core.util.logging.Logger;
import com.polarion.core.util.types.Text;
import com.polarion.platform.core.IPlatform;
import com.polarion.platform.core.PlatformContext;
import com.polarion.subterra.base.data.model.ICustomField;
import com.polarion.subterra.base.data.model.IPrimitiveType;
import com.xpn.xwiki.api.Context;
import java.util.Properties;

// Referenced classes of package com.nextedy.polarion.checklist:
//            IChecklistService, Checklist, ChecklistConf, ChecklistProduct

public class DocumentChecklistView
{

    public DocumentChecklistView(IChecklistService checklistService)
    {
        mode = "edit";
        hideInPdf = false;
        title = null;
        this.checklistService = checklistService;
    }

    public DocumentChecklistView document(IModule document)
    {
        module = document;
        project = module.getProjectId();
        return this;
    }

    public DocumentChecklistView workitem(IWorkItem item)
    {
        workitem = item;
        project = item.getProjectId();
        return this;
    }

    public DocumentChecklistView checklist(String chkl)
    {
        checklistId = chkl;
        return this;
    }

    public DocumentChecklistView hideInPdf()
    {
        hideInPdf = true;
        return this;
    }

    public DocumentChecklistView title(String title)
    {
        this.title = title;
        return this;
    }

    public DocumentChecklistView view(Object view)
    {
        mode = "edit";
        if(view instanceof Context)
        {
            Context context = (Context)view;
            if(context.get("pdf_generate") != null)
                mode = "pdf";
        }
        return this;
    }

    public String returnError(String message)
    {
        StringBuffer render = new StringBuffer();
        render.append("<div class=\"errormessage\"><span class=\"messagetype\" style=\"font-weight:bold;\">Checklist Render Error: </span>");
        render.append(message);
        render.append("</div>");
        return render.toString();
    }

    public String render()
    {
        StringBuffer render;
        if(checklistId == null)
            return returnError("You need to pass the checklist id - call checlist(CHECKLISTID) on DocumentChecklistView.");
        if(module == null && workitem == null)
            return returnError("You need to pass the reference to document - call checlist(DOCUMENT) on DocumentChecklistView.");
        if(module != null)
        {
            ICustomField cf = module.getCustomFieldPrototype(checklistId);
            if(cf.getType() instanceof IPrimitiveType)
            {
                IPrimitiveType primitiveType = (IPrimitiveType)cf.getType();
                if(!primitiveType.getTypeName().equals("com.polarion.core.util.types.Text"))
                    return returnError((new StringBuilder("The document checklist custom field '")).append(checklistId).append("' is not of type 'Text' but it is: ").append(cf.getType()).append(". (or the custom fields is not defined). Please, configure this custom field properly.").toString());
            } else
            {
                return returnError((new StringBuilder("The document checklist custom field '")).append(checklistId).append("' is not of type 'Text' but it is: ").append(cf.getType()).append(". (or the custom fields is not defined). Please, configure this custom field properly.").toString());
            }
        } else
        {
            ICustomField cf = workitem.getCustomFieldPrototype(checklistId);
            if(cf.getType() instanceof IPrimitiveType)
            {
                IPrimitiveType primitiveType = (IPrimitiveType)cf.getType();
                if(!primitiveType.getTypeName().equals("com.polarion.core.util.types.Text"))
                    return returnError((new StringBuilder("The workitem checklist custom field '")).append(checklistId).append("' is not of type 'Text' but it is: ").append(cf.getType()).append(". (or the custom fields is not defined). Please, configure this custom field properly.").toString());
            } else
            {
                return returnError((new StringBuilder("The workitem checklist custom field '")).append(checklistId).append("' is not of type 'Text' but it is: ").append(cf.getType()).append(". (or the custom fields is not defined). Please, configure this custom field properly.").toString());
            }
        }
        render = new StringBuffer();
        Checklist checklist;
        ChecklistConf checklistConf;
        boolean defHideInPdf;
        String type;
        if(module != null)
        {
            checklist = checklistService.parse(module, checklistId);
            checklistConf = checklistService.getChecklistConf(module, checklistId);
            type = module.getType().getId();
        } else
        {
            checklist = checklistService.parse(workitem, checklistId);
            checklistConf = checklistService.getChecklistConf(workitem, checklistId);
            type = workitem.getType().getId();
        }
        Properties props = Util.getContextProperties(project);
        defHideInPdf = Util.getTypedConfigBoolean(props, "nextedy.checklist._TYPEID._FIELDID.hideInPdf", type, checklistId, false);
        if(mode.equals("pdf") && (hideInPdf || defHideInPdf))
            return "";
        License license;
        String clazz;
        String version;
        try
        {
            if(title != null)
            {
                render.append("<h4 class='heading-1-1-1'>");
                render.append(title);
                render.append("</h4>");
            }
            render.append("{pre}<textarea style='display:none;'>");
            render.append(checklist.toText().getContent());
            render.append("</textarea>{/pre}");
            if(mode.equals("pdf"))
            {
                render.append("{pre}");
                render.append(checklist.toText().convertToHTML().getContent());
                render.append("{/pre}");
                return render.toString();
            }
        }
        catch(Exception e)
        {
            log.error(e.getLocalizedMessage(), e);
            return returnError(e.getLocalizedMessage());
        }
        render.append((new StringBuilder("{pre}<textarea id='checklist-data_")).append(checklistId).append("' style='display:none;'>").toString());
        render.append(checklist.toJSON());
        render.append("</textarea>{/pre}");
        render.append((new StringBuilder("{pre}<textarea id='checklist-conf_")).append(checklistId).append("' style='display:none;'>").toString());
        render.append(checklistConf.toJSON());
        render.append("</textarea>{/pre}");
        license = ChecklistProduct.getInstance().getLicense();
        if(!license.getStatus().getStatus().equals("OK"))
        {
            clazz = "violet";
            if(license.getStatus().getStatus().equals("INVALID"))
                clazz = "red";
            else
            if(license.getStatus().getStatus().equals("INFO"))
                clazz = "yellow";
            render.append((new StringBuilder("<div style=\"display:none\" id=\"license_")).append(checklistId).append("\">").toString());
            render.append((new StringBuilder("\t<div class=\"ui ")).append(clazz).append(" message\">").toString());
            render.append(license.getStatus().getMessage());
            render.append("\t  <br/>");
            render.append("\t  <a href=\"https://nextedy.freshdesk.com/support/solutions/48000449721\" target=\"_blank\">Help & Documentation</a> | <a rel=\"nooopener\" target=\"_top\" href=\"mailto:info@nextedy.com\">Contact us</a> | <a href=\"https://checklist.nextedy.com/pricing/\" target=\"_blank\">Get a quote</a>");
            render.append(" </div>");
            render.append("</div>");
        }
        version = ChecklistProduct.getInstance().getVersion();
        render.append((new StringBuilder("<iframe data-id='")).append(checklistId).append("' ").append("id='checklist-frame").append(checklistId).append("' ").append("data-version='").append(version).append("' ").append("src='/polarion/nxchecklist/checklist-doc.html?v=").append(version).append("' ").append("style='width:100%;border:0px;' >").append("</iframe>").toString());
        return render.toString();
    }

    private static Logger log = LogFactory.getLogger(com/nextedy/polarion/checklist/DocumentChecklistView);
    private static final ITrackerService trackerService = (ITrackerService)PlatformContext.getPlatform().lookupService(com/polarion/alm/tracker/ITrackerService);
    private IModule module;
    private IWorkItem workitem;
    private String project;
    private String checklistId;
    private String mode;
    private boolean hideInPdf;
    private String title;
    private IChecklistService checklistService;

}
