package org.bahmni.module.fhircdss.api.validator;

import org.bahmni.module.fhircdss.api.exception.CdssException;
import org.bahmni.module.fhircdss.api.model.cdsservice.CDSService;
import org.bahmni.module.fhircdss.api.model.cdsservice.CDSServices;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.openmrs.api.AdministrationService;
import org.openmrs.api.context.Context;
import org.openmrs.api.context.UserContext;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;

import static org.bahmni.module.fhircdss.api.service.CdssOrderSelectService.CDSS_SERVER_BASE_URL_GLOBAL_PROP;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

public class CdsServiceValidatorTest {

    @InjectMocks
    private CdsServiceValidator cdsServiceValidator;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    @Qualifier("adminService")
    AdministrationService administrationService;

    @Mock
    private UserContext userContext;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    private MockedStatic<Context> contextMock;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        contextMock = mockStatic(Context.class);
        contextMock.when(Context::getAdministrationService).thenReturn(administrationService);
    }

    @After
    public void tearDown() {
        contextMock.close();
    }

    @Test
    public void shouldPassValidateService_whenCdssEngineAccessedWithValidService() {
        CDSServices cdsServices = getServices();
        when(restTemplate.getForObject("http://localhost", CDSServices.class)).thenReturn(cdsServices);
        when(administrationService.getGlobalProperty(CDSS_SERVER_BASE_URL_GLOBAL_PROP)).thenReturn("http://localhost");

        cdsServiceValidator.validate("medication-order-select");
    }

    @Test
    public void shouldThrowException_whenCdssEngineAccessedWithInvalidService() {
        CDSServices cdsServices = getServices();
        when(restTemplate.getForObject("http://localhost", CDSServices.class)).thenReturn(cdsServices);
        when(administrationService.getGlobalProperty(CDSS_SERVER_BASE_URL_GLOBAL_PROP)).thenReturn("http://localhost");

        thrown.expect(CdssException.class);
        thrown.expectMessage("CDSService invalid-service unavailable in the configured CDSS System");

        cdsServiceValidator.validate("invalid-service");
    }

    @Test
    public void shouldThrowException_whenGlobalPropertyForCdssEndPointIsNotConfigured() {
        CDSServices cdsServices = getServices();
        when(restTemplate.getForObject("http://localhost", CDSServices.class)).thenReturn(cdsServices);
        when(administrationService.getGlobalProperty(CDSS_SERVER_BASE_URL_GLOBAL_PROP)).thenReturn("");

        thrown.expect(CdssException.class);
        thrown.expectMessage("CDSS Host URL is empty");

        cdsServiceValidator.validate("medication-order-select");
    }

    private CDSServices getServices() {
        CDSServices cdsServices = new CDSServices();
        CDSService medicationOrderSelect = new CDSService();
        medicationOrderSelect.setId("medication-order-select");
        CDSService drugDrugCDSService = new CDSService();
        drugDrugCDSService.setId("drug-drug-service");
        cdsServices.setServices(Arrays.asList(medicationOrderSelect, drugDrugCDSService));
        return cdsServices;
    }
}