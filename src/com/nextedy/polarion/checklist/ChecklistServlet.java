// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   ChecklistServlet.java

package com.nextedy.polarion.checklist;

import com.nextedy.polarion.commons.util.LogFactory;
import com.polarion.alm.tracker.*;
import com.polarion.alm.tracker.model.ITestRun;
import com.polarion.alm.tracker.model.ITrackerProject;
import com.polarion.core.util.logging.Logger;
import com.polarion.platform.ITransactionService;
import com.polarion.platform.core.IPlatform;
import com.polarion.platform.core.PlatformContext;
import com.polarion.platform.persistence.IDataService;
import com.polarion.subterra.base.data.identification.ObjectId;
import com.polarion.subterra.base.location.Location;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import javax.servlet.ServletException;
import javax.servlet.http.*;

// Referenced classes of package com.nextedy.polarion.checklist:
//            IChecklistService

public class ChecklistServlet extends HttpServlet
{

    public ChecklistServlet()
    {
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException
    {
        throw new RuntimeException("doGet not implemented");
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException
    {
        try
        {
            postChecklistData(req, resp);
        }
        catch(Exception e)
        {
            log.error(e.getLocalizedMessage(), e);
            processError("cannot post checklist", req, resp);
        }
    }

    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException
    {
        throw new RuntimeException("doPut not implemented");
    }

    private void postChecklistData(HttpServletRequest request, HttpServletResponse response)
        throws IOException
    {
        PrintWriter out;
        String checklist;
        String projectId;
        String document;
        String testrun;
        String plan;
        String workitem;
        String data;
        response.setContentType("text/html; charset=UTF-8");
        out = response.getWriter();
        checklist = request.getParameter("checklist");
        projectId = request.getParameter("project");
        document = request.getParameter("document");
        testrun = request.getParameter("testrun");
        plan = request.getParameter("plan");
        workitem = request.getParameter("workitem");
        data = request.getParameter("data");
        txService.beginTx();
        try
        {
            ITrackerProject project = trackerService.getTrackerProject(projectId);
            if(document != null)
            {
                com.polarion.alm.tracker.model.IModule module = trackerService.getModuleManager().getModule(project, Location.getLocation(document));
                checklistService.store(data, module, checklist);
            } else
            if(testrun != null)
            {
                String ostr = (new StringBuilder("/default/")).append(projectId).append("${TestRun}").append(testrun).toString();
                com.polarion.subterra.base.data.identification.IObjectId oid = ObjectId.getObjectIdFromString(ostr);
                ITestRun module = (ITestRun)trackerService.getDataService().getInstance(oid);
                checklistService.store(data, module, checklist);
            } else
            if(plan != null)
            {
                com.polarion.alm.tracker.model.IPlan module = trackerService.getPlanningManager().getPlan(projectId, plan, null);
                checklistService.store(data, module, checklist);
            } else
            {
                com.polarion.alm.tracker.model.IWorkItem wi = project.getWorkItem(workitem);
                checklistService.store(data, wi, checklist);
            }
            break MISSING_BLOCK_LABEL_411;
        }
        catch(RuntimeException e)
        {
            log.error(e.getLocalizedMessage(), e);
            response.sendError(500);
        }
        try
        {
            txService.commitTx();
        }
        catch(Exception e)
        {
            log.error(e.getLocalizedMessage(), e);
            response.sendError(500);
        }
        out.print("OK");
        break MISSING_BLOCK_LABEL_452;
        Exception exception;
        exception;
        try
        {
            txService.commitTx();
        }
        catch(Exception e)
        {
            log.error(e.getLocalizedMessage(), e);
            response.sendError(500);
        }
        out.print("OK");
        throw exception;
        try
        {
            txService.commitTx();
        }
        catch(Exception e)
        {
            log.error(e.getLocalizedMessage(), e);
            response.sendError(500);
        }
        out.print("OK");
    }

    private void processError(String error, HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException
    {
        dumpParameters(request);
        response.setContentType("text/html; charset=UTF-8");
        response.getWriter().println(error);
    }

    private void dumpParameters(HttpServletRequest request)
    {
        log.info("\tparameters:[");
        for(Iterator iterator = request.getParameterMap().entrySet().iterator(); iterator.hasNext(); log.info("\t]}"))
        {
            java.util.Map.Entry e = (java.util.Map.Entry)iterator.next();
            log.info((new StringBuilder("\t\t {")).append((String)e.getKey()).append("=[").toString());
            for(int i = 0; i < ((String[])e.getValue()).length; i++)
                log.info((new StringBuilder(String.valueOf(((String[])e.getValue())[i]))).append(";").toString());

        }

        log.info("\t]");
    }

    private static Logger log = LogFactory.getLogger(com/nextedy/polarion/checklist/ChecklistServlet);
    private static final String TEXT_HTML = "text/html; charset=UTF-8";
    private static final String APPLICATION_JSON = "application/json; charset=UTF-8";
    private static final String TEXT_XML = "text/xml; charset=UTF-8";
    private static final long serialVersionUID = 1L;
    private static IChecklistService checklistService = (IChecklistService)PlatformContext.getPlatform().lookupService(com/nextedy/polarion/checklist/IChecklistService);
    private static final ITransactionService txService = (ITransactionService)PlatformContext.getPlatform().lookupService(com/polarion/platform/ITransactionService);
    private static final ITrackerService trackerService = (ITrackerService)PlatformContext.getPlatform().lookupService(com/polarion/alm/tracker/ITrackerService);

}
