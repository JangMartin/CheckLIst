// Decompiled by Jad v1.5.8g. Copyright 2001 Pavel Kouznetsov.
// Jad home page: http://www.kpdus.com/jad.html
// Decompiler options: packimports(3) 
// Source File Name:   ChecklistSetupService.java

package com.nextedy.polarion.checklist.internal;

import com.nextedy.polarion.commons.ITemplateService;
import com.nextedy.polarion.commons.util.LogFactory;
import com.polarion.alm.projects.IProjectLifecycleManager;
import com.polarion.alm.projects.IProjectService;
import com.polarion.core.util.StreamUtils;
import com.polarion.core.util.logging.Logger;
import com.polarion.platform.ITransactionService;
import com.polarion.platform.core.IPlatform;
import com.polarion.platform.core.PlatformContext;
import com.polarion.platform.service.repository.IRepositoryConnection;
import com.polarion.platform.service.repository.IRepositoryService;
import com.polarion.subterra.base.location.ILocation;
import com.polarion.subterra.base.location.Location;
import java.io.*;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.eclipse.core.runtime.Platform;
import org.osgi.framework.Bundle;

public class ChecklistSetupService
    implements ITemplateService
{

    public ChecklistSetupService()
    {
    }

    public static ChecklistSetupService getInstance()
    {
        return adminService;
    }

    public String installTemplate()
    {
        String path;
        Bundle bundle = Platform.getBundle("com.nextedy.polarion.checklist");
        String baseVersion = ((String)bundle.getHeaders().get("Bundle-Version")).toString();
        boolean isDev = false;
        if(baseVersion.indexOf("qualifier") != -1)
            isDev = true;
        if(isDev)
        {
            URL entry = bundle.getEntry("build/checklist/com.nextedy.polarion.checklist/template/checklist_template.zip");
            try
            {
                entry = Platform.resolve(entry);
                path = entry.getPath();
            }
            catch(IOException e)
            {
                throw new RuntimeException(e);
            }
        } else
        {
            path = bundle.getLocation();
            path = path.substring("reference:file:".length());
            path = (new StringBuilder(String.valueOf(System.getProperty("com.polarion.home")))).append(File.separator).append(path).append(File.separator).append("..").append(File.separator).append("..").append(File.separator).append("..").append(File.separator).append("template").append(File.separator).append("checklist_template.zip").toString();
        }
        transactionService.beginTx();
        log.info((new StringBuilder("Uploading project template:")).append(path).toString());
        saveUploadedProjectTemplates(path);
        transactionService.endTx(false);
        if(transactionService.txExists())
            try
            {
                transactionService.endTx(true);
            }
            catch(Exception e)
            {
                log.error("Unable to rollback transaction", e);
                return (new StringBuilder("Unable to upload project template:")).append(path).toString();
            }
        return "OK:Demo project template was installed.";
        Exception e;
        e;
        String s;
        log.error((new StringBuilder("Unable to upload project template:")).append(path).toString(), e);
        s = (new StringBuilder("Unable to upload project template:")).append(path).toString();
        if(transactionService.txExists())
            try
            {
                transactionService.endTx(true);
            }
            catch(Exception e)
            {
                log.error("Unable to rollback transaction", e);
                return (new StringBuilder("Unable to upload project template:")).append(path).toString();
            }
        return s;
        Exception exception;
        exception;
        if(transactionService.txExists())
            try
            {
                transactionService.endTx(true);
            }
            catch(Exception e)
            {
                log.error("Unable to rollback transaction", e);
                return (new StringBuilder("Unable to upload project template:")).append(path).toString();
            }
        throw exception;
    }

    public boolean isTemplateInstalled()
    {
        return projectService.getLifecycleManager().getAllProjectTemplateIDs().contains("checklist_template");
    }

    private void saveUploadedProjectTemplates(String serverPath)
        throws Exception
    {
        Set foundIDpaths = null;
        File tempZipFile = new File(serverPath);
        foundIDpaths = findIdPaths(tempZipFile, StandardCharsets.UTF_8);
        if(!foundIDpaths.isEmpty())
            saveZipProjectTemplates(tempZipFile, foundIDpaths, StandardCharsets.UTF_8);
    }

    private Set findIdPaths(File tempZipFile, Charset charset)
        throws Exception
    {
        Set foundIDpaths;
        Exception exception;
        foundIDpaths = new HashSet();
        exception = null;
        Object obj = null;
        ZipInputStream zis = new ZipInputStream(new FileInputStream(tempZipFile), charset);
        for(ZipEntry entry = null; (entry = zis.getNextEntry()) != null;)
        {
            Matcher matcher = Pattern.compile(".+[/\\\\]template.properties").matcher(entry.getName());
            if(matcher.find())
            {
                String newIDPath = matcher.group().replaceFirst("[/\\\\]template.properties", "");
                foundIDpaths.add(newIDPath);
            }
        }

        if(zis != null)
            zis.close();
        break MISSING_BLOCK_LABEL_157;
        exception;
        if(zis != null)
            zis.close();
        throw exception;
        Exception exception1;
        exception1;
        if(exception == null)
            exception = exception1;
        else
        if(exception != exception1)
            exception.addSuppressed(exception1);
        throw exception;
        return foundIDpaths;
    }

    private void saveZipProjectTemplates(File tempZipFile, Set foundTemplateIDs, Charset charset)
    {
        ZipInputStream zis = null;
        try
        {
            zis = new ZipInputStream(new FileInputStream(tempZipFile), charset);
            ZipEntry entry = null;
            IRepositoryConnection connection = repositoryService.getConnection(TEMPLATES_ROOT_REPO);
            deleteExistingLocationsBeforeUpload(connection, foundTemplateIDs);
            while((entry = zis.getNextEntry()) != null) 
            {
                String filePath = getRelativePathWithTemplateID(entry.getName(), foundTemplateIDs);
                if(filePath != null)
                {
                    ILocation fileLocation = TEMPLATES_ROOT_REPO.append(filePath);
                    if(startsWithAnyOf(entry.getName(), foundTemplateIDs))
                    {
                        if(!entry.isDirectory())
                        {
                            byte suckStream[] = StreamUtils.suckStream(zis, false);
                            connection.create(fileLocation, new ByteArrayInputStream(suckStream));
                        }
                        if(entry.isDirectory())
                            connection.makeFolders(fileLocation);
                    }
                }
            }
            break MISSING_BLOCK_LABEL_185;
        }
        catch(IOException e)
        {
            log.error("Unable to upload file", e);
        }
        StreamUtils.safeClose(zis);
        break MISSING_BLOCK_LABEL_190;
        Exception exception;
        exception;
        StreamUtils.safeClose(zis);
        throw exception;
        StreamUtils.safeClose(zis);
    }

    private void deleteExistingLocationsBeforeUpload(IRepositoryConnection connection, Set foundTemplateIDs)
    {
        for(Iterator iterator = foundTemplateIDs.iterator(); iterator.hasNext();)
        {
            String templateIDPath = (String)iterator.next();
            ILocation loc = null;
            if(templateIDPath.contains("/"))
                loc = TEMPLATES_ROOT_REPO.append(templateIDPath.substring(templateIDPath.lastIndexOf("/") + 1));
            else
                loc = TEMPLATES_ROOT_REPO.append(templateIDPath);
            if(connection.exists(loc))
                connection.delete(loc);
        }

    }

    private String getRelativePathWithTemplateID(String name, Set foundTemplatePaths)
    {
        for(Iterator iterator = foundTemplatePaths.iterator(); iterator.hasNext();)
        {
            String foundIDPath = (String)iterator.next();
            if(name.startsWith(foundIDPath))
            {
                String replaceAll = foundIDPath.replaceAll(".[^/]+$", "");
                String relativeName = name.replaceFirst(replaceAll, "");
                return relativeName.startsWith("/") ? relativeName.substring(1) : relativeName;
            }
        }

        return null;
    }

    private boolean startsWithAnyOf(String name, Set foundTemplatePaths)
    {
        for(Iterator iterator = foundTemplatePaths.iterator(); iterator.hasNext();)
        {
            String foundIDPath = (String)iterator.next();
            if(name.startsWith(foundIDPath))
                return true;
        }

        return false;
    }

    private static Logger log = LogFactory.getLogger(com/nextedy/polarion/checklist/internal/ChecklistSetupService);
    private static final String CP437 = "CP437";
    public static final ILocation TEMPLATES_ROOT_REPO = Location.getLocationWithRepository("default", "/.polarion/projects/templates/");
    protected static IProjectService projectService = (IProjectService)PlatformContext.getPlatform().lookupService(com/polarion/alm/projects/IProjectService);
    protected static IRepositoryService repositoryService = (IRepositoryService)PlatformContext.getPlatform().lookupService(com/polarion/platform/service/repository/IRepositoryService);
    protected static ITransactionService transactionService = (ITransactionService)PlatformContext.getPlatform().lookupService(com/polarion/platform/ITransactionService);
    private static ChecklistSetupService adminService = new ChecklistSetupService();

}
