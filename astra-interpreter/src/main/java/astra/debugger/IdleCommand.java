package astra.debugger;

public class IdleCommand implements DebuggerCommand {
	public String execute(DebuggerWorker worker, String[] bits) {
		return OK;
	}
}
