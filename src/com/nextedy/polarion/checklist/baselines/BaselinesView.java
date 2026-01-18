// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   BaselinesView.java

package com.nextedy.polarion.checklist.baselines;

import com.nextedy.polarion.checklist.*;
import com.nextedy.polarion.commons.model.ObjectID;
import com.nextedy.polarion.commons.util.LogFactory;
import com.polarion.alm.shared.api.model.ModelObjectsSearch;
import com.polarion.alm.shared.api.model.eo.EnumOptionField;
import com.polarion.alm.shared.api.model.eo.EnumOptionRenderer;
import com.polarion.alm.shared.api.model.fields.*;
import com.polarion.alm.shared.api.model.wi.*;
import com.polarion.alm.shared.api.transaction.*;
import com.polarion.alm.shared.api.utils.html.HtmlBuilderTargetSelector;
import com.polarion.alm.tracker.ITrackerService;
import com.polarion.alm.tracker.model.IModule;
import com.polarion.alm.tracker.model.IWorkItem;
import com.polarion.core.util.RunnableWEx;
import com.polarion.core.util.logging.Logger;
import com.polarion.platform.core.IPlatform;
import com.polarion.platform.core.PlatformContext;
import com.polarion.platform.persistence.IDataService;
import com.xpn.xwiki.api.Context;
import java.io.*;
import java.util.*;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;

// Referenced classes of package com.nextedy.polarion.checklist.baselines:
//            Baseline

public class BaselinesView
{

    public BaselinesView(IChecklistService checklistService)
    {
        mode = "edit";
        hideInPdf = false;
        title = null;
        this.checklistService = checklistService;
    }

    public BaselinesView document(IModule document)
    {
        this.document = document;
        checklistSettings = ChecklistSettings.getSettings(document);
        return this;
    }

    public BaselinesView checklist(String chkl)
    {
        checklistId = chkl;
        return this;
    }

    public BaselinesView hideInPdf()
    {
        hideInPdf = true;
        return this;
    }

    public BaselinesView title(String title)
    {
        this.title = title;
        return this;
    }

    public BaselinesView view(Object view)
    {
        this.view = view;
        mode = "edit";
        if(view instanceof Context)
        {
            Context context = (Context)view;
            if(context.get("pdf_generate") != null)
                mode = "pdf";
            revision = (String)context.get("revision");
        }
        return this;
    }

    public String render()
    {
        if(revision != null)
            return (String)trackerService.getDataService().doOutsideBaseline(new RunnableWEx() {

                public String runWEx()
                    throws Exception
                {
                    return (String)TransactionalExecutor.executeSafelyInReadOnlyTransaction(new RunnableInReadOnlyTransaction() {

                        public String run(ReadOnlyTransaction tx)
                        {
                            String query = checklistSettings.getBaselineItemQuery(revision);
                            for(Iterator items = tx.workItems().search().query(query).iterator(); items.hasNext();)
                                workitem = (WorkItem)items.next();

                            if(workitem == null)
                            {
                                return (new StringBuilder("<b>No baseline work item for revision:")).append(revision).append("</b><br>").append(query).toString();
                            } else
                            {
                                DocumentChecklistView documentChecklistView = checklistService.getDocumentChecklistView();
                                return documentChecklistView.workitem(workitem.getOldApi()).checklist(checklistId).view(view).render();
                            }
                        }

                        public volatile Object run(ReadOnlyTransaction readonlytransaction)
                        {
                            return run(readonlytransaction);
                        }

                        final _cls1 this$1;

                    
                    {
                        this$1 = _cls1.this;
                        super();
                    }
                    }
);
                }

                public volatile Object runWEx()
                    throws Exception
                {
                    return runWEx();
                }

                final BaselinesView this$0;


            
            {
                this$0 = BaselinesView.this;
                super();
            }
            }
);
        else
            return (String)TransactionalExecutor.executeSafelyInReadOnlyTransaction(new RunnableInReadOnlyTransaction() {

                public String run(ReadOnlyTransaction tx)
                {
                    VelocityContext velocityContext = new VelocityContext();
                    velocityContext.put("document", document);
                    List baselines = getBaselines(tx);
                    if(baselines.isEmpty())
                        return (new StringBuilder("No baseline work items for query:")).append(checklistSettings.getBaselineItemsQuery()).toString();
                    velocityContext.put("baselines", baselines);
                    velocityContext.put("baselineManager", this);
                    StringWriter writer = new StringWriter();
                    try
                    {
                        Velocity.evaluate(velocityContext, writer, "BaselineManager", loadTemplate("baselines.vm"));
                    }
                    catch(Exception e)
                    {
                        BaselinesView.LOG.error(e.getLocalizedMessage(), e);
                    }
                    return writer.toString();
                }

                public volatile Object run(ReadOnlyTransaction readonlytransaction)
                {
                    return run(readonlytransaction);
                }

                final BaselinesView this$0;

            
            {
                this$0 = BaselinesView.this;
                super();
            }
            }
);
    }

    private String loadTemplate(String name)
        throws IOException
    {
        InputStream vm = null;
        String template;
        vm = getClass().getResourceAsStream(name);
        if(vm == null)
            throw new IOException((new StringBuilder("Template ")).append(name).append(" not found!").toString());
        StringBuffer vmTemplate = new StringBuffer();
        byte bytes[] = new byte[1024];
        int readBytes;
        while((readBytes = vm.read(bytes)) > 0) 
            vmTemplate.append(new String(bytes, 0, readBytes));
        template = vmTemplate.toString();
        break MISSING_BLOCK_LABEL_115;
        Exception exception;
        exception;
        if(vm != null)
            vm.close();
        throw exception;
        if(vm != null)
            vm.close();
        return template;
    }

    public List getBaselines(ReadOnlyTransaction tx)
    {
        List baselines = new LinkedList();
        String moduleQueryName = document.getModuleNameWithSpace();
        Baseline bs;
        for(Iterator items = tx.workItems().search().query(checklistSettings.getBaselineItemsQuery()).sort(checklistSettings.getBaselineItemBaselineField()).iterator(); items.hasNext(); baselines.add(bs))
        {
            WorkItem wi = (WorkItem)items.next();
            bs = new Baseline();
            bs.setWorkitemId(ObjectID.getId(wi.getOldApi()));
            bs.setId(wi.getOldApi().getValue("baseline").toString());
            String title = wi.fields().title().get();
            if(title != null && !title.trim().equals(bs.getId()))
                bs.setLabel((new StringBuilder(String.valueOf(bs.getId()))).append(" - ").append(title).toString());
            else
                bs.setLabel(bs.getId());
            bs.setDate((String)wi.fields().created().render().htmlFor().dleEditor());
            bs.setItemLabel((String)((WorkItemRenderer)((WorkItemRenderer)((WorkItemRenderer)wi.render().withIcon(false)).withLinks()).openLinksInNewWindow()).htmlFor().dleEditor());
            bs.setStatus((String)((EnumOptionRenderer)wi.fields().status().render().withIcon()).htmlFor().dleEditor());
            String url = (new StringBuilder("/polarion/#/project/")).append(document.getProjectId()).append("/wiki/").append(moduleQueryName.replace(" / ", "/")).append("?revision=").append(bs.getId()).toString();
            bs.setUrl(url);
        }

        return baselines;
    }

    private static final Logger LOG = LogFactory.getLogger(com/nextedy/polarion/checklist/baselines/BaselinesView);
    private static final ITrackerService trackerService = (ITrackerService)PlatformContext.getPlatform().lookupService(com/polarion/alm/tracker/ITrackerService);
    private IModule document;
    private WorkItem workitem;
    private String checklistId;
    private String mode;
    private boolean hideInPdf;
    private String title;
    private Object view;
    private String revision;
    private ChecklistSettings checklistSettings;
    private IChecklistService checklistService;











}
