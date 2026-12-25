package com.technod.grading.infra;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import tools.jackson.databind.json.JsonMapper;

/** Claude API를 흉내 내는 로컬 서버. SDK를 그대로 쓰면서 실제 API는 부르지 않는다. */
class FakeClaudeServer implements AutoCloseable {

	record Reply(int status, String body, Duration delay) {
	}

	record Received(String path, String beta, String body) {
	}

	private final HttpServer server;
	private final ExecutorService executor = Executors.newCachedThreadPool();
	private final List<Received> received = new CopyOnWriteArrayList<>();
	private volatile List<Reply> replies = List.of();

	FakeClaudeServer() {
		try {
			server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		server.createContext("/", this::handle);
		server.setExecutor(executor);
		server.start();
	}

	/** 요청 순서대로 응답한다. 마지막 응답은 계속 되풀이한다. */
	FakeClaudeServer reply(Reply... replies) {
		this.replies = List.of(replies);
		return this;
	}

	static Reply message(String stopReason, String text) {
		String body = JsonMapper.shared().writeValueAsString(Map.of(
				"id", "msg_1", "type", "message", "role", "assistant", "model", "claude-opus-5-5",
				"content", List.of(Map.of("type", "text", "text", text)),
				"stop_reason", stopReason,
				"usage", Map.of("input_tokens", 10, "output_tokens", 20)));
		return new Reply(200, body, Duration.ZERO);
	}

	static Reply error(int status) {
		return new Reply(status, "{\"type\":\"error\",\"error\":{\"type\":\"api_error\",\"message\":\"x\"}}", Duration.ZERO);
	}

	static Reply slow(Duration delay) {
		return new Reply(200, "{}", delay);
	}

	String url() {
		return "http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort();
	}

	List<Received> received() {
		return received;
	}

	private void handle(HttpExchange exchange) throws IOException {
		try (exchange) {
			String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
			List<String> betas = exchange.getRequestHeaders().getOrDefault("anthropic-beta", List.of());
			received.add(new Received(exchange.getRequestURI().getPath(), String.join(",", betas), body));
			Reply reply = replies.get(Math.min(received.size(), replies.size()) - 1);
			Thread.sleep(reply.delay());
			byte[] bytes = reply.body().getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(reply.status(), bytes.length);
			exchange.getResponseBody().write(bytes);
		}
		catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	@Override
	public void close() {
		server.stop(0);
		executor.shutdownNow();
	}

}
