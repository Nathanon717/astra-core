package astra.lang;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import astra.core.Intention;
import astra.core.Module;
import astra.eis.EISAgent;
import astra.eis.EISEvent;
import astra.eis.EISFormula;
import astra.eis.EISService;
import astra.event.Event;
import astra.formula.Formula;
import astra.formula.Predicate;
import astra.reasoner.EISFormulaNodeFactory;
import astra.reasoner.NewReasoner;
import astra.reasoner.Unifier;
import astra.reasoner.unifier.EISEventUnifier;
import astra.reasoner.util.AbstractEvaluateVisitor;
import astra.reasoner.util.LogicVisitor;
import astra.reasoner.util.RenameVisitor;
import astra.reasoner.util.VariableVisitor;
import astra.term.Funct;
import astra.term.ListTerm;
import astra.term.Primitive;
import astra.term.Term;
import astra.term.Variable;
import astra.type.Type;
import eis.exceptions.ActException;
import eis.exceptions.NoEnvironmentException;
import eis.iilang.Identifier;
import eis.iilang.Numeral;
import eis.iilang.Parameter;

/**
 * This API implements support for deploying and managing EIS environments.
 * 
 * <p>
 * While ASTRA provides language level support for EIS events, formulae, and 
 * actions; this is only part of the picture. Support is also required for
 * deploying, configuring and managing EIS environments. This API provides 
 * that additional support.
 * </p>
 * <p>
 * To write and agent that can use an EIS environment, the following minimum 
 * number of steps is necessary:
 * </p>
 * <ol>
 * <li>Launch the environment</li>
 * <li>Join the environment</li>
 * <li>Link to an entity in the environment</li>
 * <li>Start the environment</li>
 * </ol>
 * <p>
 * This can be implemented using the following code:
 * </p>
 * <code>
 * module EISAPI eis;
 * 
 * rule +!main(list args) {<br>
 * &nbsp;&nbsp;&nbsp;&nbsp;eis.launch("tower", "towerenv.jar");<br>
 * &nbsp;&nbsp;&nbsp;&nbsp;eis.join("tower");<br>
 * &nbsp;&nbsp;&nbsp;&nbsp;eis.link("gripper");<br>
 * &nbsp;&nbsp;&nbsp;&nbsp;eis.startEnv();<br>
 * }
 * </code>
 *   
 * @author Rem Collier
 *
 */
public class EIS extends Module {
    public static String AUTO_EVENT_SIGNATURE = "$eis";

	static {
		NewReasoner.factories.put(EISFormula.class, new EISFormulaNodeFactory());
		Unifier.eventFactory.put(EISEvent.class, new EISEventUnifier());
		AbstractEvaluateVisitor.addFormulaHandler(new AbstractEvaluateVisitor.Handler<EISFormula>() {
			public Class<EISFormula> getType() { return EISFormula.class; }
			public Object handle(LogicVisitor visitor, EISFormula formula, boolean passByalue) {
				if (formula.entity() != null) {
					return new EISFormula((Term) formula.entity().accept(visitor), (Predicate) formula.predicate().accept(visitor));
				}
				return new EISFormula((Predicate) formula.predicate().accept(visitor));
			}
		});
		RenameVisitor.addFormulaHandler(new RenameVisitor.Handler<EISFormula>() {
			public Class<EISFormula> getType() { return EISFormula.class; }
			public Object handle(LogicVisitor visitor, EISFormula eisFormula, String modifier, Map<Integer, Term> bindings) {
				if (eisFormula.entity() != null) {
					return new EISFormula((Term) eisFormula.entity().accept(visitor), (Predicate) eisFormula.predicate().accept(visitor));
				}
				return new EISFormula((Predicate) eisFormula.predicate().accept(visitor));
			}
		});
		VariableVisitor.addFormulaHandler(new VariableVisitor.Handler<EISFormula>() {
			public Class<EISFormula> getType() { return EISFormula.class; }
			public Object handle(LogicVisitor visitor, EISFormula formula, Set<Variable> variables) {
				formula.predicate().accept(visitor);
				return null;
			}
		});
	}

	private static Map<String, EISService> services = new HashMap<>();

	private String id;
	private EISService service;
	private boolean blocking = true;
	
	/**
	 * Action that launches a new EIS environment from the specified url 
	 * 
	 * @param jar the url of the jar file containing the environment 
	 * @return true if the action succeeds, false otherwise
	 */
	@ACTION
	public boolean launch(String id, String jar) {
		// If the module has been linked to an environment, don't allow another 
		// environment to be started...
		if (service != null) return false;
		if (services.get(id) != null) return false;
		services.put(this.id=id, service = new EISService(jar));
		agent.addSource(new EISAgent(agent, service));
		return true;
	}

	/**
	 * Initialise the EIS Environment with no parameters
	 * 
	 * @return true if the action succeeds, false otherwise
	 */
	@ACTION
	public boolean init() {
		return init(new ListTerm());
	}

	/**
	 * Initialise the default EIS Environment with the parameters given in 
	 * keys and values. Specifically, the first key is matched to the first
	 * value, the second key to the second value, and so on...
	 * 
	 * @param parameters parameters that are passed when initializing the EIS environment
	 * @return true if the action succeeds, false otherwise
	 */
	@ACTION
	public boolean init(ListTerm parameters) {
		if (service == null) throw new RuntimeException("No EIS Service available.");
		
		Map<String, Parameter> map = new HashMap<String,Parameter>();
		for (Term term : parameters) {
			Funct f = (Funct) term;
			Object obj = ((Primitive<?>) f.termAt(0)).value();
			if (obj instanceof Number) {
				map.put(f.functor(), new Numeral((Number) obj));
			} else {
				map.put(f.functor(), new Identifier(obj.toString()));
			}
		}
		
		service.init(map);
		return true;
	}
	

	/**
	 * Reset the default EIS Environment with no parameters
	 * 
	 * @return true if the action succeeds, false otherwise
	 */
	@ACTION
	public boolean reset() {
		return reset(new ListTerm(), new ListTerm());
	}

	/**
	 * Reset the default EIS Environment with the parameters given in 
	 * keys and values. Specifically, the first key is matched to the first
	 * value, the second key to the second value, and so on...
	 * 
	 * @param keys list of keys
	 * @param values list of values
	 * @return true if the action succeeds, false otherwise
	 */
	@SuppressWarnings("unchecked")
	@ACTION
	public boolean reset(ListTerm keys, ListTerm values) {
		if (service == null) throw new RuntimeException("No EIS Service available.");
		
		Map<String, Parameter> map = new HashMap<String,Parameter>();
		for (int i=0;i<keys.size(); i++) {
			Object obj = ((Primitive<?>) values.get(i)).value();
			if (obj instanceof Number) {
				map.put(((Primitive<String>) keys.get(i)).value(), new Numeral((Number) obj));
			} else {
				map.put(((Primitive<String>) keys.get(i)).value(), new Identifier(obj.toString()));
			}
		}
		
		service.init(map);
		return true;
	}

	@TERM
	public String id() {
		return id;
	}
	
	/**
	 * Action that registers an agent with an existing EIS environment 
	 * (if it exists) and sets it as the default environment. The action
	 * fails if the environment does not exist.
	 * 
	 * @return true if the action succeeds, false otherwise
	 */
	@ACTION
	public boolean join(String id) {
		if (service != null) throw new RuntimeException("Already connected to an EIS Service.");

		service = services.get(this.id=id);
		agent.addSource(new EISAgent(agent, service));
		return true;
	}

	/**
	 * Action that links an agent to an entity in the default environment 
	 * with the same name as the agent. The action fails if the agent is 
	 * not registered with the default environment.
	 * 
	 * @return true if the action succeeds, false otherwise
	 */
	@ACTION
	public boolean link() {
		return link(agent.name());
	}

	/**
	 * Action that links an agent to an entity in the environment with 
	 * identifier, id, to the entity with the given name. The action 
	 * fails if the agent is not registered with the environment.
	 * 
	 * @param entity the entity name
	 * @return true if the action succeeds, false otherwise
	 */
	@ACTION
	public boolean link(String entity) {
		if (service == null) throw new RuntimeException("No EIS Service available.");
		
		EISAgent agt = service.get(agent.name());
		
		if (agt == null) throw new RuntimeException("No EIS Agent available.");;
		return agt.associcateEntity(entity);
	}

	/**
	 * Action that starts the default environment if it is in a 
	 * paused state. The action fails if the agent is not registered
	 * with the environment.
	 * 
	 * @return true if the action succeeds, false otherwise
	 */
	@ACTION
	public boolean start() {
		if (service == null) throw new RuntimeException("No EIS Service available.");
		service.eisStart();
		return true;
	}

	/**
	 * Term that returns a list of free entity names in the default environment.
	 * 
	 * @return a list of free entities
	 */
	@TERM
	public ListTerm freeEntities() {
		if (service == null) throw new RuntimeException("No EIS Service available.");
		
		ListTerm list = new ListTerm();
		for (String entity : service.getFreeEntities()) {
			list.add(Primitive.newPrimitive(entity));
		}
		return list;
	}
	
	
	/**
	 * Term that returns a list of all entity names in the default environment.
	 * 
	 * @return a list of all the entities
	 */
	@TERM
	public ListTerm allEntities() {
		if (service == null) throw new RuntimeException("No EIS Service available.");
		
		ListTerm list = new ListTerm();
		for (String entity : service.getAllEntities()) {
			list.add(Primitive.newPrimitive(entity));
		}
		return list;
	}
	
	/**
	 * Term that returns the type of the specified entity in the default environment.
	 * 
	 * @param name the entity name
	 * @return the type of the specified entity
	 */
	@TERM
	public String getEntityType(String name) {
		if (service == null) throw new RuntimeException("No EIS Service available.");
		
		return service.queryEntityType(name);
	}
	
	/**
	 * Term that returns the state of the default environment.
	 * 
	 * @return the environment state
	 */
	@TERM
	public String getState() {
		if (service == null) throw new RuntimeException("No EIS Service available.");
		
		return service.getEnvironmentState();
	}
	
	@ACTION
	public boolean perform(String entity, String action, ListTerm terms) {
		if (service == null) throw new RuntimeException("No EIS Service available.");
		
		EISAgent agt = service.get(agent.name());
		try {
			agt.invoke(entity == null ? agt.defaultEntity():entity, new Predicate(action, terms.toArray(new Term[terms.size()])));
		} catch (ActException e) {
			e.printStackTrace();
			return false;
		} catch (NoEnvironmentException e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}

	@ACTION
	public boolean perform(String action, ListTerm terms) {
		return perform(null, action, terms);
	}

	@ACTION
	public boolean perform(String action) {
		return perform(action, new ListTerm());
	}

	@ACTION
	public boolean perform(String entity, String action) {
		return perform(entity, action, new ListTerm());
	}

	@ACTION
	public boolean perform(Funct action) {
		return perform(action.functor(), new ListTerm(action.terms()));
	}
	
	@ACTION
	public boolean perform(String entity, Funct action) {
		return perform(entity, action.functor(), new ListTerm(action.terms()));
	}
	
	@FORMULA
	public Formula check(String entity, String predicate, ListTerm terms) {
		return new EISFormula(Primitive.newPrimitive(entity), new Predicate(predicate, terms.toArray(new Term[terms.size()])));
	}

	@FORMULA
	public Formula check(String predicate, ListTerm terms) {
		return check(service.get(agent.name()).defaultEntity(), predicate, terms);
	}

	@FORMULA
	public Formula check(String entity, Funct function) {
		if (entity == null) {
			System.out.println("[EIS: " + agent.name() + "] NO ENTITY LINKED");
			return Predicate.FALSE;
		}
		return new EISFormula(Primitive.newPrimitive(entity), new Predicate(function.functor(), function.terms()));
	}

	@FORMULA
	public Formula check(Funct function) {
		return check(service.get(agent.name()).defaultEntity(), function);
	}

	@EVENT( symbols = {"+","-"}, types = {"string", "funct"}, signature="$eis" )
	public Event event(String symbol, Term entity, Term term) {
		return new EISEvent(
				symbol.charAt(0),
				entity,
				term
		);
	}
	
	@EVENT( symbols = {"+","-"}, types = {"funct"}, signature="$eis" )
	public Event event(String symbol, Term term) {
		return new EISEvent(
				symbol.charAt(0),
				new Variable(Type.STRING, "_"),
				term
		);
	}

	@EVENT( symbols={}, types = {"funct"}, signature="$eis" )
	public Event environment(Term term) {
		return new EISEvent(
				EISEvent.ENVIRONMENT,
				term
		);
	}

	public Event auto_event(String symbol, Predicate event) {
        return new EISEvent(
			symbol.charAt(0), 
			new Variable(Type.STRING, "_"),
			new Funct(event.predicate(), event.terms())
		);
    }
	private int sensorState = 0;
	
	@SENSOR
	public void sense() {
		if (service == null) return;
		if (service.get(agent.name()) == null) return;
		
		if (blocking) {
			switch (sensorState) {
			case 0:
				sensorState = 1;
				new Thread(new Runnable() {
					public void run() {
						service.get(agent.name()).sense();
						sensorState = 2;
					}
				}).start();
				break;
			case 2:
				service.get(agent.name()).updatePercepts();
				sensorState = 0;
			}
		}
	}
	
	@ACTION
	public boolean sensorBlocking(boolean blocking) {
		this.blocking = blocking;
		return true;
	}

	/**
	 * Action that dumps EIS beliefs to the console.
	 * 
	 * @return true if the action succeeds, false otherwise
	 */
	@ACTION
	public boolean dumpState() {
		java.lang.System.out.println("----------------------------------------------------------------------------------------------");
		java.lang.System.out.println("EIS BELIEF DUMP FOR: " + agent.name());
		if (service == null) {
			java.lang.System.out.println("No connected EIS Service");
		} else {
			java.lang.System.out.println("Environment: " + service.getJarFile());
			service.get(agent.name()).dumpBeliefs();
		}
		java.lang.System.out.println("----------------------------------------------------------------------------------------------");
		return true;
	}
	
	public boolean auto_action(Intention context, Predicate action) {
		boolean result = perform(new Funct(action.predicate(), action.terms()));
		return result;
	}
	
	public Formula auto_formula(Predicate formula) {
		return check(service.get(agent.name()).defaultEntity(), new Funct(formula.predicate(), formula.terms()));
	}
}
