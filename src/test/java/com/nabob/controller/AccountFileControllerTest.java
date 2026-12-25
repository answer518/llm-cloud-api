package com.nabob.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.nabob.controller.req.FolderCreatReq;
import com.nabob.dto.AccountDTO;
import com.nabob.interceptor.LoginInterceptor;
import com.nabob.service.AccountFileService;

@ExtendWith(MockitoExtension.class)
class AccountFileControllerTest {

    @Mock
    private AccountFileService accountFileService;

    @InjectMocks
    private AccountFileController accountFileController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(accountFileController).build();
        LoginInterceptor.threadLocal.set(AccountDTO.builder().id(1001L).build());
    }

    @AfterEach
    void tearDown() {
        LoginInterceptor.threadLocal.remove();
    }

    @Test
    void createFolderUsesAuthenticatedAccountAndReturnsFolderId() throws Exception {
        when(accountFileService.createFolder(any(FolderCreatReq.class))).thenReturn(88L);

        mockMvc.perform(post("/api/file/v1/create_folder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "folderName": "资料",
                                  "parentId": 0,
                                  "accountId": 9999
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(88));

        ArgumentCaptor<FolderCreatReq> requestCaptor = ArgumentCaptor.forClass(FolderCreatReq.class);
        verify(accountFileService).createFolder(requestCaptor.capture());

        FolderCreatReq request = requestCaptor.getValue();
        assertThat(request.getFolderName()).isEqualTo("资料");
        assertThat(request.getParentId()).isZero();
        assertThat(request.getAccountId()).isEqualTo(1001L);
    }

    @Test
    void uploadReturnsSuccessWithoutExposingAStorageUrl() throws Exception {
        mockMvc.perform(multipart("/api/file/v1/upload")
                        .file(new org.springframework.mock.web.MockMultipartFile(
                                "file",
                                "report.pdf",
                                "application/pdf",
                                "content".getBytes()))
                        .param("fileName", "report.pdf")
                        .param("parentId", "0")
                        .param("fileSize", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(nullValue()));

        ArgumentCaptor<com.nabob.controller.req.FileUploadReq> requestCaptor =
                ArgumentCaptor.forClass(
                        com.nabob.controller.req.FileUploadReq.class);
        verify(accountFileService).fileUpload(requestCaptor.capture());
        assertThat(requestCaptor.getValue().getAccountId()).isEqualTo(1001L);
    }
}
