package com.zemic.zos.news.management.service;

import com.actionsoft.apps.resource.plugin.profile.DCPluginProfile;
import com.actionsoft.bpms.commons.formfile.model.delegate.FormFile;
import com.actionsoft.bpms.org.model.DepartmentModel;
import com.actionsoft.bpms.org.model.UserMapModel;
import com.actionsoft.bpms.org.model.UserModel;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.server.fs.DCContext;
import com.actionsoft.bpms.server.fs.file.WriteDCFile;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.local.SDK;
import com.alibaba.druid.util.StringUtils;
import com.zemic.zos.news.management.command.FileCommand;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.enums.*;
import com.zemic.zos.news.management.model.VehicleModel;
import com.zemic.zos.news.management.vo.DropDownVo;
import com.zemic.zos.news.management.vo.FileVo;
import com.zemic.zos.news.management.vo.UserInfoVo;
import org.apache.commons.collections4.CollectionUtils;

import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class CommonService {
    public List<DropDownVo> dropdown(String dropdownType) {
        List<DropDownVo> results = new ArrayList<>();
        switch (dropdownType) {
            case "LicenseType":
                results = licenseTypeDropdown();
                break;
            case "FuelType":
                results = fuelTypeDropdown();
                break;
            case "FuelGrade":
                results = fuelGradeDropdown();
                break;
            case "VehicleType":
                results = vehicleTypeDropdown();
                break;
            case "RideType":
                results = rideTypeDropdown();
                break;
            case "UseVehicleType":
                results = useVehicleTypeDropdown();
                break;
            case "VehicleServiceType":
                results = vehicleSericeTypeDropdown();
                break;
            case "VehicleSource":
                results = vehicleSourceDropdown();
                break;
            default:
                throw new AWSDataAccessException(ErrorMessage.DropDownNotExist);
        }
        return results;
    }

    private List<DropDownVo> licenseTypeDropdown() {
        return Arrays.stream(LicenseType.values()).map(x -> new DropDownVo(x.name(), x.name())).collect(Collectors.toList());
    }

    private List<DropDownVo> fuelTypeDropdown() {
        return Arrays.stream(FuelType.values()).map(x -> new DropDownVo(String.valueOf(x.getCode()), x.getDescription())).collect(Collectors.toList());
    }

    private List<DropDownVo> fuelGradeDropdown() {
        return Arrays.stream(FuelGrade.values()).map(x -> new DropDownVo(String.valueOf(x.getCode()), x.getDescription())).collect(Collectors.toList());
    }

    private List<DropDownVo> vehicleTypeDropdown() {
        return Arrays.stream(VehicleType.values()).map(x -> new DropDownVo(String.valueOf(x.getCode()), x.getDescription())).collect(Collectors.toList());
    }

    private List<DropDownVo> rideTypeDropdown() {
        return Arrays.stream(RideType.values()).map(x -> new DropDownVo(String.valueOf(x.getCode()), x.getDescription())).collect(Collectors.toList());
    }

    private List<DropDownVo> useVehicleTypeDropdown() {
        return Arrays.stream(UseVehicleType.values()).map(x -> new DropDownVo(String.valueOf(x.getCode()), x.getDescription())).collect(Collectors.toList());
    }

    private List<DropDownVo> vehicleSericeTypeDropdown() {
        return Arrays.stream(VehicleServiceType.values()).map(x -> new DropDownVo(String.valueOf(x.getCode()), x.getDescription())).collect(Collectors.toList());
    }

    private List<DropDownVo> vehicleSourceDropdown() {
        return Arrays.stream(VehicleSource.values()).map(x -> new DropDownVo(String.valueOf(x.getCode()), x.getDescription())).collect(Collectors.toList());
    }

    public String getDepartmentName(String id) {
        DepartmentModel departmentModel = SDK.getORGAPI().getDepartmentById(id);
        if (departmentModel == null) {
            return null;
        }
        return departmentModel.getName();
    }
    public String getDepartmentNameByUserId(String id) {
        UserModel user = SDK.getORGAPI().getUserByUniqueId(id);
        if (user == null) {
            return null;
        }
        DepartmentModel departmentModel = SDK.getORGAPI().getDepartmentById(user.getDepartmentId());
        if (departmentModel == null) {
            return null;
        }
        return departmentModel.getName();
    }
    public String getUserName(String id) {
        UserModel user = SDK.getORGAPI().getUserByUniqueId(id);
        if (user == null) {
            return null;
        }
        return user.getUserName();
    }
    public String getUserNames(String ids, String splits) {
        return SDK.getORGAPI().getUserNames(ids, splits);
    }
    public String getUserNameByUid(String id) {
        UserModel user = SDK.getORGAPI().getUser(id);
        if (user == null) {
            return null;
        }
        return user.getUserName();
    }
    public String getUserMobile(String id) {
        UserModel user = SDK.getORGAPI().getUserByUniqueId(id);
        if (user == null) {
            return null;
        }
        return user.getMobile();
    }

    public String getUserNo(String id) {
        UserModel user = SDK.getORGAPI().getUser(id);
        if (user == null) {
            return null;
        }
        return user.getUserNo();
    }

    /*public String upFileLocal(FileCommand fileCommand, InputStream inputStream, UserContext userContext) {
        try (final InputStream stream = inputStream) {

            com.actionsoft.bpms.commons.formfile.model.FormFileModel fileModel = new com.actionsoft.bpms.commons.formfile.model.FormFileModel();
            fileModel.setId(UUIDGener.getUUID());
            fileModel.setAppId(SystemNewsConstant.APP_ID);
            fileModel.setBoName(fileCommand.getBoName());
            fileModel.setBoId(fileCommand.getBoId());
            fileModel.setBoItemName(VehicleModel.FIELD_FILES);
            fileModel.setCreateUser(userContext.getUID());
            fileModel.setFileName(fileCommand.getFileName());
            fileModel.setFileSize(fileCommand.getFileSize());
            fileModel.setOrderIndex(fileCommand.getOrderIndex());
            String projectPath = System.getProperty("user.dir"); // 获取当前项目路径
            File file = new File(projectPath + File.separator + "vmapp");
            if (!file.exists()) {
                new File(projectPath + File.separator + "vmapp").mkdir();
            }

            String filePath = projectPath + File.separator + "vmapp" + File.separator + fileModel.getId() + "." + getExtension(fileModel.getFileName()); // 构建文件路径

            SDK.getBOAPI().upFile(fileModel, stream);

//            SDK.getBOAPI().getFile(fileModel, stream);
            FileOutputStream fos = new FileOutputStream(filePath);
            byte[] buffer = new byte[1024];
            int length;
            // 从输入流读取数据到缓冲区，然后将缓冲区的数据写入输出流
            while ((length = stream.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }
            // 关闭流
            fos.flush();
            fos.close();
            return filePath + "@" + fileModel.getId();
        } catch (Exception e) {
            throw new AWSDataAccessException("文件上传失败" + e);
        }
    }*/

    public String getFileName(String boId, String fileId) {
        List<FormFile> fileList = SDK.getBOAPI().getFiles(boId, "FILES");
        if (CollectionUtils.isEmpty(fileList) || fileList.stream().noneMatch(x -> x.getId().equals(fileId))) {
            return null;
        }
        return fileList.stream().filter(x -> x.getId().equals(fileId)).findFirst().get().getFileName();
    }

    private static String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return (dotIndex == -1) ? "" : fileName.substring(dotIndex + 1);
    }

    public String upFiles(FileCommand fileCommand, InputStream inputStream, UserContext userContext) {
        try (final InputStream stream = inputStream) {
            com.actionsoft.bpms.commons.formfile.model.FormFileModel fileModel = new com.actionsoft.bpms.commons.formfile.model.FormFileModel();
            fileModel.setId(UUIDGener.getUUID());
            fileModel.setAppId(SystemNewsConstant.APP_ID);
            fileModel.setBoName(fileCommand.getBoName());
            fileModel.setBoId(fileCommand.getBoId());
            fileModel.setBoItemName(VehicleModel.FIELD_FILES);
            fileModel.setCreateUser(userContext.getUID());
            fileModel.setFileName(fileCommand.getFileName());
            fileModel.setFileSize(fileCommand.getFileSize());
            fileModel.setOrderIndex(fileCommand.getOrderIndex());

            DCPluginProfile dcPluginProfile = SDK.getDCAPI().getDCProfile(SystemNewsConstant.APP_ID, SystemNewsConstant.RepositoryName);

            DCContext dcContext = new DCContext(userContext, dcPluginProfile, SystemNewsConstant.APP_ID, fileModel.getId(), VehicleModel.FIELD_FILES, fileModel.getFileName());

            WriteDCFile.getInstance().write(new DataInputStream(stream), dcContext);
//            SDK.getDCAPI().write(stream, dcContext);
            SDK.getBOAPI().upFile(fileModel, stream);
            return fileModel.getId();
        } catch (Exception e) {
            throw new AWSDataAccessException("文件上传失败" + e);
        }
    }


    public List<FileVo> getFileVo(String fileId, String boId, String field) {
        List<FileVo> results = new ArrayList<>();
        if (StringUtils.isEmpty(fileId)) {
            return results;
        }
        List<FormFile> fileList = SDK.getBOAPI().getFiles(boId, field);
        if (CollectionUtils.isEmpty(fileList)) {
            return results;
        }
        fileList = fileList.stream().sorted(Comparator.comparing(FormFile::getOrderIndex)).collect(Collectors.toList());
        for (FormFile formFile : fileList) {
            if (fileId.contains(formFile.getId())) {
                results.add(new FileVo(formFile.getId(),
                        formFile.getFileName(),
                        String.valueOf(formFile.getFileSize()),
                        formFile.getOrderIndex()));
            }
        }
        return results;
    }


    // 根据文件扩展名识别文件类型
    private static String recognizeFileType(String filename) {
        switch (filename.toLowerCase()) {
            case "txt":
                return "text/plain";
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            // 添加更多文件类型的识别逻辑
            default:
                return "application/octet-stream"; // 默认类型
        }
    }


    public UserInfoVo getUserInfo(UserContext userContext) {
        UserInfoVo userInfoVo = new UserInfoVo();
        userInfoVo.setUserNo(userContext.getUserModel().getUserNo());
        userInfoVo.setUserName(userContext.getUserName());
        userInfoVo.setOrgName(userContext.getCompanyModel().getName());
        userInfoVo.setDepartments(getAllDepartmentByChildId(userContext.getDepartmentModel().getId()).stream().map(DepartmentModel::getName).sorted(Comparator.reverseOrder()).collect(Collectors.toList()));

        userInfoVo.setUserInfo(SDK.getPortalAPI().getUserInfo(userContext, userContext.getUID()));
        userInfoVo.setUserPhoto(SDK.getPortalAPI().getUserPhoto(userContext, userContext.getUID()));
        userInfoVo.setMobile(userContext.getUserModel().getMobile());
        userInfoVo.setUserDepartments(this.getUserDepartments(userContext.getUID()));
//        AppContext notificationApp = SDK.getAppAPI().getAppContext("com.actionsoft.apps.notification");
//        if (notificationApp != null) {
//            String sourceAppId = SystemNewsConstant.APP_ID;
//            // 服务地址
//            String aslp = "aslp://com.actionsoft.apps.notification/sendMessage";
//            HashMap<String, Object> params = new HashMap<String, Object>();
//            params.put("sender", "admin");
//            params.put("targetIds", "admin");
//            params.put("myVar", "1");// 自定义变量
//            HashMap<String, String> data = new HashMap<>();
//            data.put("myVar", "1");// 自定义变量
//            data.put("data", "应用发出的测试消息!" + userContext.getUserModel().getMobile());// 自定义变量
//            params.put("content", JSONObject.fromObject(data).toString());
//            params.put("level", "info");
//            params.put("systemName", MyFormatter.DEMO_NAME);
//            SDK.getAppAPI().callASLP(SDK.getAppAPI().getAppContext(sourceAppId), aslp, params);
//        }
        return userInfoVo;
    }

    private List<DepartmentModel> getAllDepartmentByChildId(String id) {
        List<DepartmentModel> results = new ArrayList<>();
        DepartmentModel departmentModel = SDK.getORGAPI().getDepartmentById(id);
        if (departmentModel == null) {
            return results;
        }
        results.add(departmentModel);
        if (!"0".equals(departmentModel.getParentDepartmentId())) {
            results.addAll(getParentDepartmentByChildId(departmentModel.getParentDepartmentId()));
        }
        return results;
    }

    private List<DepartmentModel> getParentDepartmentByChildId(String id) {
        List<DepartmentModel> results = new ArrayList<>();
        DepartmentModel departmentModel = SDK.getORGAPI().getDepartmentById(id);
        if (departmentModel == null) {
            return results;
        }
        results.add(departmentModel);
        if (!"0".equals(departmentModel.getParentDepartmentId())) {
            results.addAll(getParentDepartmentByChildId(departmentModel.getParentDepartmentId()));
        }
        return results;
    }


    public List<DropDownVo> getUserDepartments(String uid){
        UserModel userModel = SDK.getORGAPI().getUser(uid);
        List<UserMapModel> userMaps = SDK.getORGAPI().getUserMaps(uid);
        List<DropDownVo> departments = new ArrayList<>();
        departments.add(new DropDownVo(userModel.getDepartmentId(), this.getDepartmentName(userModel.getDepartmentId())));
        if(CollectionUtils.isNotEmpty(userMaps)){
            for (UserMapModel userMap : userMaps) {
                departments.add(new DropDownVo(userMap.getDepartmentId(), this.getDepartmentName(userMap.getDepartmentId())));
            }
        }
        return departments;
    }
}
