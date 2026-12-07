package org.eclipse.dex.server.demo.config;

import java.util.concurrent.Executors;

import org.eclipse.dex.server.californium.DexServer;
import org.eclipse.dex.server.californium.registration.CaliforniumRegistrationStore;
import org.eclipse.dex.server.demo.auto.DataRecorder;
import org.eclipse.dex.server.demo.auto.LwM2mDBRecorder;
import org.eclipse.dex.server.demo.db.HibRegistrationStore;
import org.eclipse.dex.server.demo.filters.ApiAuthService;
import org.eclipse.dex.server.demo.interceptors.ServiceInterceptor;
import org.eclipse.dex.server.demo.services.CommonService;
import org.eclipse.dex.server.demo.services.DashboardService;
import org.eclipse.dex.server.demo.services.DeviceService;
import org.eclipse.dex.server.demo.services.FirmwareService;
import org.eclipse.dex.server.demo.services.HierarchyGroupService;
import org.eclipse.dex.server.demo.services.HierarchyItemService;
import org.eclipse.dex.server.demo.services.HierarchyTitleService;
import org.eclipse.dex.server.demo.services.IntegratedFileService;
import org.eclipse.dex.server.demo.services.LoginService;
import org.eclipse.dex.server.demo.services.Lwm2mControlService;
import org.eclipse.dex.server.demo.services.ObjectAuthService;
import org.eclipse.dex.server.demo.services.ObjectDefinitionService;
import org.eclipse.dex.server.demo.services.ObservationInfoService;
import org.eclipse.dex.server.demo.services.ResourceAuthService;
import org.eclipse.dex.server.demo.services.ResourceDefinitionService;
import org.eclipse.dex.server.demo.services.SecurityService;
import org.eclipse.dex.server.demo.services.TemporaryFileService;
import org.eclipse.dex.server.demo.services.TrackerService;
import org.eclipse.dex.server.demo.services.UserLevelService;
import org.eclipse.dex.server.demo.services.UserPermissionService;
import org.eclipse.dex.server.demo.services.UserService;
import org.eclipse.dex.server.demo.smartcity.base.services.CameraService;
import org.eclipse.dex.server.demo.smartcity.base.services.EliFoaForestMapService;
import org.eclipse.dex.server.demo.smartcity.base.services.EliHrfRfhrService;
import org.eclipse.dex.server.demo.smartcity.base.services.EliKhcAccService;
import org.eclipse.dex.server.demo.smartcity.base.services.EliKmaAws10mService;
import org.eclipse.dex.server.demo.smartcity.base.services.EliKmaDfsShrtService;
import org.eclipse.dex.server.demo.smartcity.base.services.EliKmaEarthInfmService;
import org.eclipse.dex.server.demo.smartcity.base.services.EliKmaInformService;
import org.eclipse.dex.server.demo.smartcity.base.services.EliNemEmreService;
import org.eclipse.dex.server.demo.smartcity.base.services.EliNemFirsService;
import org.eclipse.dex.server.demo.smartcity.base.services.EliRtsaOccuridService;
import org.eclipse.dex.server.demo.smartcity.base.services.Er112vService;
import org.eclipse.dex.server.demo.smartcity.base.services.Er119Service;
import org.eclipse.dex.server.demo.smartcity.base.services.ErEventService;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptAtchService;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptAtchTempService;
import org.eclipse.dex.server.demo.smartcity.base.services.Es112MtmdaReceptService;
import org.eclipse.dex.server.demo.smartcity.base.services.MgService;
import org.eclipse.dex.server.demo.smartcity.base.services.StatisticsService;
import org.eclipse.dex.server.demo.utils.LwM2MAsyncRequestHelper;
import org.eclipse.dex.server.model.LwM2mModelProvider;
import org.eclipse.dex.server.security.SecurityStore;
import org.glassfish.hk2.utilities.binding.AbstractBinder;

public class JerseyBinder extends AbstractBinder{

	CaliforniumRegistrationStore registrationStore;
	LwM2mModelProvider modelProvider;
	DexServer lwServer;
	
	public JerseyBinder(DexServer lwServer, CaliforniumRegistrationStore registrationStore, LwM2mModelProvider modelProvider) {
		this.lwServer = lwServer;
		this.registrationStore = registrationStore;
		this.modelProvider = modelProvider;
		
		Lwm2mControlService.setServer(lwServer);
	}

	@Override
	protected void configure() {		
		
		try {
			
			bindAsContract(ApiAuthService.class);		
			bind((DexServer)lwServer).to(DexServer.class);
			bind((HibRegistrationStore)registrationStore).to(HibRegistrationStore.class);
			bind(modelProvider).to(LwM2mModelProvider.class);
			bind(lwServer.getSecurityStore()).to(SecurityStore.class);			
			
			//=========================		
			
			final ObjectDefinitionService objectDefinitionService = new ObjectDefinitionService(modelProvider);
			final LwM2mDBRecorder recorder = new LwM2mDBRecorder();		
			
			bind(lwServer).to(DexServer.class);		
			bind(recorder).to(DataRecorder.class);			
			
			bind(new CommonService()).to(CommonService.class);
			
			bind(objectDefinitionService).to(ObjectDefinitionService.class);
			bind(new ResourceDefinitionService(modelProvider, objectDefinitionService)).to(ResourceDefinitionService.class);		
			
			bind(new ObjectAuthService()).to(ObjectAuthService.class);	
			bind(new ResourceAuthService()).to(ResourceAuthService.class);		
			
			bind(new DeviceService(lwServer)).to(DeviceService.class);				
			
			bind(new IntegratedFileService()).to(IntegratedFileService.class);
			bind(new TemporaryFileService()).to(TemporaryFileService.class);
			
			bind(new FirmwareService()).to(FirmwareService.class);			
			
			bind(ServiceInterceptor.generateService(HierarchyItemService.class)).to(HierarchyItemService.class);
			bind(ServiceInterceptor.generateService(HierarchyGroupService.class)).to(HierarchyGroupService.class);			
			bind(ServiceInterceptor.generateService(HierarchyTitleService.class)).to(HierarchyTitleService.class);			
			
			bind(Lwm2mControlService.getInstance()).to(Lwm2mControlService.class);
			bind(new LwM2MAsyncRequestHelper(lwServer, Executors.newFixedThreadPool(50))).to(LwM2MAsyncRequestHelper.class);
			bind(new DashboardService()).to(DashboardService.class);
			
			bind(new ObservationInfoService()).to(ObservationInfoService.class);
			bind(new SecurityService()).to(SecurityService.class);
			
			bind(new TrackerService()).to(TrackerService.class);		
			
			bind(new UserService()).to(UserService.class);	
			
			bind(new LoginService()).to(LoginService.class);	
			
			bind(new UserPermissionService()).to(UserPermissionService.class);
			bind(new UserLevelService()).to(UserLevelService.class);	
			
			// smartcity bind
			bind(new EliFoaForestMapService()).to(EliFoaForestMapService.class);
			bind(new EliHrfRfhrService()).to(EliHrfRfhrService.class);
			bind(new EliKhcAccService()).to(EliKhcAccService.class);
			bind(new EliKmaAws10mService()).to(EliKmaAws10mService.class);
			bind(new EliKmaDfsShrtService()).to(EliKmaDfsShrtService.class);
			bind(new EliKmaEarthInfmService()).to(EliKmaEarthInfmService.class);
			bind(new EliKmaInformService()).to(EliKmaInformService.class);
			bind(new EliNemEmreService()).to(EliNemEmreService.class);
			bind(new EliNemFirsService()).to(EliNemFirsService.class);
			bind(new EliRtsaOccuridService()).to(EliRtsaOccuridService.class);
			bind(new Er112vService()).to(Er112vService.class);
			bind(new Er119Service()).to(Er119Service.class);
			bind(new Es112MtmdaReceptService()).to(Es112MtmdaReceptService.class);
			bind(new Es112MtmdaReceptAtchService()).to(Es112MtmdaReceptAtchService.class);
			bind(new Es112MtmdaReceptAtchTempService()).to(Es112MtmdaReceptAtchTempService.class);
			bind(new MgService()).to(MgService.class);
			
			//camera bind
			bind(new CameraService()).to(CameraService.class);
			//event
			bind(new ErEventService()).to(ErEventService.class);
			//statistics
			bind(new StatisticsService()).to(StatisticsService.class);
			
		} catch (Exception e) {			
			e.printStackTrace();			
			System.exit(-1);
		} 	
		
		
	}
}
