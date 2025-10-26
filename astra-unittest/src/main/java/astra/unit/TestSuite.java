package astra.unit;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;

import astra.core.ASTRAClass;
import astra.core.ASTRAClassNotFoundException;
import astra.core.Agent;
import astra.core.Intention;
import astra.core.Rule;
import astra.core.Scheduler;
import astra.event.GoalEvent;
import astra.execution.TestSchedulerStrategy;
import astra.formula.Goal;
import astra.formula.Predicate;
import astra.messaging.LocalMQService;
import astra.messaging.MessageService;
import astra.term.Primitive;
import astra.term.Term;


public class TestSuite {
	/**
	 * Class to represent a test record
	 *  
	 * @author Rem
	 */
	private static class Test implements Comparable<Test> {
		public Test(String agent, Goal goal) {
			this.agent = agent;
			this.goal = goal;
		}
		String agent;
		Goal goal;
		String message;
		int steps;
		boolean result;
			
		public String toString() {
			return "["+(result ? "PASSED":"FAILED") + "] " + agent+"."+goal.formula().predicate()+" (steps: " + steps + ") -> " + message;
		}

		@Override
		public int compareTo(Test t) {
			return goal.toString().compareTo(t.goal.toString());
		}
	}
	
	/**
	 * The test classes
	 */
	protected List<String> testClasses = new LinkedList<String>();
	
	/**
	 * The test records
	 */
	protected List<Test> records = new LinkedList<Test>();
	
	/**
	 * The test record currently being evaluated.
	 */
	private Test current;
	
	
	public TestSuite(String[] tests) {
		for(String test : tests) {
			testClasses.add(test);
		}
	}
	
	/**
	 * Execution of the test suite: 
	 * - for each test class specified in the test set, an agent is created
	 *   - the test records for that test class are identified 
	 *   - the !setup(TestSuite) goal is executed
	 *   - each test record is executed
	 *   - the !teardown(TestSuite) goal is executed.
	 *   - the agent is terminated  
	 */
	public void execute() {
		// Scheduler.setStrategy(new DummySchedulerStrategy());
		Scheduler.setStrategy(new TestSchedulerStrategy());
		MessageService.installService("local", new LocalMQService());
		MessageService.getService("local").configure("logging", "on");
		MessageService.getService("local").start();
		
		try {
			for (String clazz : testClasses) {
				// The next line of code create an agent whose name is the key part of the entry and
				// whose type (class) is the value part of the entry.
				ASTRAClass cls = (ASTRAClass) Class.forName(clazz).newInstance();

				buildTestList(cls);
				
				// Create the test agent
				Agent agent = cls.newInstance(clazz);
				
				// Now execute the three goals that correspond to a test: 
				executeIntention(agent, new Goal(new Predicate("setup", new Term[] {Primitive.newPrimitive(this)})));

				Collections.sort(records);

				for (int i=0; i<records.size(); i++) {
					current = records.get(i);
					executeTestIntention(agent, current.goal);
				}
				executeIntention(agent, new Goal(new Predicate("teardown", new Term[] {Primitive.newPrimitive(this)})));
				agent.terminate();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Scheduler.shutdown();
	}

	/**
	 * Contructs the test list by identifying all goals with prefix "test_". A test record is
	 * created for each such goal.
	 * 
	 * @param cls
	 * @return a list of test goals for the unit test
	 * @throws ASTRAClassNotFoundException
	 */
	private List<Goal> buildTestList(ASTRAClass cls) throws ASTRAClassNotFoundException {
		for (ASTRAClass clazz : cls.getLinearization()) {
			for(Entry<String, List<Rule>> entry : clazz.rules().entrySet()) {
				for(Rule rule : entry.getValue()) {
					if (rule.event instanceof GoalEvent) {
						GoalEvent event = (GoalEvent) rule.event;
						if (event.goal.formula().predicate().startsWith("test_") && (event.goal.formula().size() == 1)){
							records.add(new Test(cls.getCanonicalName(), new Goal(new Predicate(event.goal.formula().predicate(), new Term[] {Primitive.newPrimitive(this)}))));
						}
					}
				}
			}
		}
		return null;
	}

	/**
	 * Executes an intention to completion (identified by the agent
	 * having no more intentions).
	 * 
	 * @param agent the unit test agent to be executed
	 * @param goal the test goal to be run
	 */
	private void executeIntention(Agent agent, Goal goal) {
		agent.initialize(goal);
		do {
			agent.execute();
		} while (!agent.intentions().isEmpty());
	}

	/**
	 * Special version of the execute intention method that automatically
	 * detects the succes / failure of the test goal and updates the
	 * test record accordingly.
	 * 
	 * @param agent the unit test agent to be executed
	 * @param goal the test goal to be run
	 */
	private void executeTestIntention(Agent agent, Goal goal) {
		current.steps = 0;
		agent.initialize(goal);
		Intention intention = null;
		do {
			agent.execute();
			current.steps++;

			// if (current.steps % 100 == 0) {
			// 	System.out.println("[" + agent.name() + "] Steps: " + current.steps);
			// 	System.out.println("[" + agent.name() + "] Intentions: " +agent.intentions().toString());
			// }

			if (intention == null) intention = agent.intention();
			// if (agent.intentions().isEmpty()) System.out.println("Empty...");
		} while (!agent.intentions().isEmpty());
		System.out.println("[" + agent.name() + "] Finished: " + goal);
		System.out.println("[" + agent.name() + "] Intentions: " +agent.intentions().toString());
		System.out.println("[" + agent.name() + "] Intention: " +intention.toString());
		
		if (intention != null) { 
			if (intention.isFailed()) {
				current.message = intention.failureReason();
				current.result = false;
			} else {
				current.result = true;
			}
		}
	}

	/**
	 * Completes the test record for the current test.
	 * 
	 * @param message a textual description of the test outcome
	 * @param result boolean to indicate whether the test passed or failed
	 */
	public void testResult(String message, boolean result) {
		current.message = message;
		current.result = result;
	}
	
	/**
	 * Returns the total number of tests carried out
	 * @return the number of tests completed
	 */
	public int totalTests() {
		return records.size();
	}
	
	/**
	 * Returns the number of tests that were passed
	 * @return the number of tests passed
	 */
	public int passedTests() {
		int count = 0;
		for (Test test : records) {
			if (test.result) count++;
		}
		return count;
	}

	/**
	 * Returns the number of tests that were failed
	 * @return the number of tests failed
	 */
	public int failedTests() {
		int count = 0;
		for (Test test : records) {
			if (!test.result) count++;
		}
		return count;
	}

	/**
	 * Method that displays the outcome of the tests to the console
	 * @param suite
	 */
	public static void displayResults(TestSuite suite) {
		System.out.println("\n\nTEST RESULTS:\n====================================================");
		for (Test test : suite.records) {
			System.out.println(test);
		}
		System.out.println("====================================================");
		System.out.println("results: passed " + suite.passedTests() + " of " + suite.totalTests() + " tests");
	}
}
