package br.edu.taskmanager.service;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;
import br.edu.taskmanager.dto.TaskRequest; import br.edu.taskmanager.entity.*; import br.edu.taskmanager.exception.TaskNotFoundException; import br.edu.taskmanager.repository.TaskRepository;
import java.util.List; import java.util.Optional; import org.junit.jupiter.api.*; import org.mockito.*;
class TaskServiceTest {
 @Mock TaskRepository repository; @InjectMocks TaskService service;
 @BeforeEach void setup(){MockitoAnnotations.openMocks(this);}
 @Test void shouldListAllTasksWhenNoFiltersAreProvided(){
  // Arrange
  Task task=new Task("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.HIGH);
  when(repository.findAll()).thenReturn(List.of(task));

  // Act
  var results=service.findAll(null,null);

  // Assert
  assertEquals(1,results.size());
  assertEquals("Estudar Copilot",results.get(0).title());
  assertEquals(TaskPriority.HIGH,results.get(0).priority());
  verify(repository).findAll();
  verify(repository,never()).findByStatus(any());
  verify(repository,never()).findByTitleContainingIgnoreCase(anyString());
  verify(repository,never()).findByTitleContainingIgnoreCaseAndStatus(anyString(),any());
 }
 @Test void shouldFilterTasksByTitleIgnoringCase(){
  // Arrange
  Task task=new Task("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.HIGH);
  when(repository.findByTitleContainingIgnoreCase("COPILOT")).thenReturn(List.of(task));

  // Act
  var results=service.findAll("COPILOT",null);

  // Assert
  assertEquals(1,results.size());
  assertEquals("Estudar Copilot",results.get(0).title());
  verify(repository).findByTitleContainingIgnoreCase("COPILOT");
  verify(repository,never()).findAll();
  verify(repository,never()).findByStatus(any());
  verify(repository,never()).findByTitleContainingIgnoreCaseAndStatus(anyString(),any());
 }
 @Test void shouldFilterTasksByStatus(){
  // Arrange
  Task task=new Task("Tarefa pendente","Descrição",TaskStatus.PENDING,TaskPriority.MEDIUM);
  when(repository.findByStatus(TaskStatus.PENDING)).thenReturn(List.of(task));

  // Act
  var results=service.findAll(null,TaskStatus.PENDING);

  // Assert
  assertEquals(1,results.size());
  assertEquals(TaskStatus.PENDING,results.get(0).status());
  verify(repository).findByStatus(TaskStatus.PENDING);
  verify(repository,never()).findAll();
  verify(repository,never()).findByTitleContainingIgnoreCase(anyString());
  verify(repository,never()).findByTitleContainingIgnoreCaseAndStatus(anyString(),any());
 }
 @Test void shouldFilterTasksByTitleAndStatus(){
  // Arrange
  Task task=new Task("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.HIGH);
  when(repository.findByTitleContainingIgnoreCaseAndStatus("copilot",TaskStatus.PENDING)).thenReturn(List.of(task));

  // Act
  var results=service.findAll("copilot",TaskStatus.PENDING);

  // Assert
  assertEquals(1,results.size());
  assertEquals("Estudar Copilot",results.get(0).title());
  assertEquals(TaskStatus.PENDING,results.get(0).status());
  verify(repository).findByTitleContainingIgnoreCaseAndStatus("copilot",TaskStatus.PENDING);
  verify(repository,never()).findAll();
  verify(repository,never()).findByStatus(any());
  verify(repository,never()).findByTitleContainingIgnoreCase(anyString());
 }
 @Test void shouldCreateTaskWhenInputIsValid(){Task task=new Task("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.HIGH);when(repository.save(any(Task.class))).thenReturn(task);var result=service.create(new TaskRequest("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.HIGH));assertEquals("Estudar Copilot",result.title());assertEquals(TaskPriority.HIGH,result.priority());verify(repository).save(any(Task.class));}
 @Test void shouldPersistPriorityWhenCreatingTask(){
  // Arrange
  TaskRequest request=new TaskRequest("Tarefa prioritária","Prioridade alta",TaskStatus.PENDING,TaskPriority.HIGH);
  when(repository.save(any(Task.class))).thenAnswer(invocation->invocation.getArgument(0));

  // Act
  var result=service.create(request);

  // Assert
  ArgumentCaptor<Task> taskCaptor=ArgumentCaptor.forClass(Task.class);
  verify(repository).save(taskCaptor.capture());
  assertEquals(TaskPriority.HIGH,taskCaptor.getValue().getPriority());
  assertEquals(TaskPriority.HIGH,result.priority());
 }
 @Test void shouldUpdatePriorityWhenExistingTaskIsUpdated(){
  // Arrange
  Task task=new Task("Título antigo","Descrição",TaskStatus.PENDING,TaskPriority.LOW);
  TaskRequest request=new TaskRequest("Título atualizado","Nova descrição",TaskStatus.IN_PROGRESS,TaskPriority.MEDIUM);
  when(repository.findById(1L)).thenReturn(Optional.of(task));

  // Act
  var result=service.update(1L,request);

  // Assert
  assertEquals(TaskPriority.MEDIUM,task.getPriority());
  assertEquals(TaskPriority.MEDIUM,result.priority());
  assertEquals(TaskStatus.IN_PROGRESS,result.status());
  verify(repository).findById(1L);
 }
 @Test void shouldThrowWhenTaskDoesNotExist(){when(repository.findById(99L)).thenReturn(Optional.empty());assertThrows(TaskNotFoundException.class,()->service.findById(99L));}
 @Test void shouldDeleteExistingTask(){Task task=new Task("Tarefa válida","Descrição",TaskStatus.PENDING,TaskPriority.MEDIUM);when(repository.findById(1L)).thenReturn(Optional.of(task));service.delete(1L);verify(repository).delete(task);}
 @Test void shouldUpdateExistingTask(){Task task=new Task("Título antigo","Descrição",TaskStatus.PENDING,TaskPriority.LOW);when(repository.findById(1L)).thenReturn(Optional.of(task));var result=service.update(1L,new TaskRequest("Título novo","Nova descrição",TaskStatus.DONE,TaskPriority.HIGH));assertEquals(TaskStatus.DONE,result.status());assertEquals(TaskPriority.HIGH,result.priority());assertEquals("Título novo",result.title());}
}
