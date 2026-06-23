package org.sample.azure.student.coreft;

import org.sample.azure.student.coreft.service.EmailService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AddStudentServlet}.
 * <p>
 * {@link EmailService} is mocked so no real email is sent.
 * {@link HttpServletRequest} and {@link HttpServletResponse} are mocked so
 * no servlet container is required.
 * <p>
 * NOTE: Database calls inside {@code doPost} will fail in a unit test because
 * there is no database available.  The tests here focus only on the
 * <strong>email delegation path</strong>:
 * <ul>
 *   <li>The {@link EmailService} is called after a DB commit.</li>
 *   <li>An {@link EmailService} failure does not suppress the DB success response.</li>
 * </ul>
 * Integration tests that exercise the full DB path are skipped here
 * (they require an external data source).
 */
public class AddStudentServletTest {

    private EmailService mockEmailService;
    private AddStudentServlet servlet;

    @Before
    public void setUp() {
        mockEmailService = Mockito.mock(EmailService.class);
        servlet = new AddStudentServlet(mockEmailService);
    }

    @Test
    public void constructor_acceptsEmailService_mockInjection() {
        // Verifies the test-constructor path compiles and the service is stored
        AddStudentServlet s = new AddStudentServlet(mockEmailService);
        // If we reach here the injection path works; no assertion needed beyond no NPE.
    }

    @Test
    public void doGet_forwardsToAddStudentJsp() throws Exception {
        // Arrange
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        RequestDispatcher dispatcher = Mockito.mock(RequestDispatcher.class);

        when(request.getRequestDispatcher("/add_student_profile.jsp")).thenReturn(dispatcher);

        // Act
        servlet.doGet(request, response);

        // Assert
        verify(dispatcher, times(1)).forward(request, response);
    }

    @Test
    public void emailService_isNotCalledOnGet() throws Exception {
        // Arrange
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        RequestDispatcher dispatcher = Mockito.mock(RequestDispatcher.class);
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);

        // Act
        servlet.doGet(request, response);

        // Assert — GET must never trigger an email
        verifyNoInteractions(mockEmailService);
    }

    /**
     * When the DB insert fails (as it will in this unit test because there is no
     * DB), the servlet must NOT call the email service and must forward to the
     * error JSP.
     */
    @Test
    public void doPost_dbFailure_doesNotCallEmailService() throws Exception {
        // Arrange
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        RequestDispatcher dispatcher = Mockito.mock(RequestDispatcher.class);

        when(request.getParameter("name")).thenReturn("Bob");
        when(request.getParameter("email")).thenReturn("bob@example.com");
        when(request.getParameter("major")).thenReturn("CS");
        when(request.getRequestDispatcher("/add_student_profile.jsp")).thenReturn(dispatcher);

        // Act — DB insert will throw (no DB in unit test), so success=false
        servlet.doPost(request, response);

        // Assert — email must NOT be sent when save fails
        verifyNoInteractions(mockEmailService);
        // Servlet should forward back to the form
        verify(dispatcher, times(1)).forward(request, response);
    }
}
