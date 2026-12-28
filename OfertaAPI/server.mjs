import { createServer } from "node:http";

// Protótipo local. As ofertas ficam em memória até o processo terminar.
let latest = null;
const port = Number(process.env.PORT || 3000);

function reply(res, status, body) {
  res.writeHead(status, { "Content-Type": "application/json; charset=utf-8", "Cache-Control": "no-store" });
  res.end(body === undefined ? undefined : JSON.stringify(body));
}

function validSegment(segment) {
  return segment && Number.isFinite(segment.km) && segment.km >= 0
    && Number.isFinite(segment.minutes) && segment.minutes >= 0;
}

function parseOffer(input) {
  if (!input || typeof input.id !== "string" || !input.id.trim()
      || !Number.isFinite(input.priceBRL) || input.priceBRL <= 0
      || !validSegment(input.pickup) || !validSegment(input.trip)) return null;
  const km = input.pickup.km + input.trip.km;
  const minutes = input.pickup.minutes + input.trip.minutes;
  if (!Number.isFinite(km) || !Number.isFinite(minutes) || km <= 0 || minutes <= 0) return null;
  const perKm = input.priceBRL / km;
  const perHour = input.priceBRL * 60 / minutes;
  if (!Number.isFinite(perKm) || !Number.isFinite(perHour)) return null;
  return {
    id: input.id.trim(),
    priceBRL: input.priceBRL,
    pickup: { km: input.pickup.km, minutes: input.pickup.minutes },
    trip: { km: input.trip.km, minutes: input.trip.minutes },
    totals: { km, minutes, perKm, perHour },
    receivedAt: new Date().toISOString()
  };
}

createServer(async (req, res) => {
  const path = new URL(req.url, "http://localhost").pathname;
  if (req.method === "GET" && path === "/health") return reply(res, 200, { status: "ok", mode: "demo" });
  if (req.method === "GET" && path === "/v1/offers/latest") {
    return latest ? reply(res, 200, latest) : reply(res, 204);
  }
  if (req.method === "POST" && path === "/v1/offers") {
    try {
      const chunks = [];
      let size = 0;
      for await (const chunk of req) {
        size += chunk.length;
        if (size > 16384) return reply(res, 413, { error: "Oferta muito grande." });
        chunks.push(chunk);
      }
      const offer = parseOffer(JSON.parse(Buffer.concat(chunks).toString("utf8")));
      if (!offer) return reply(res, 400, { error: "Dados da oferta inválidos." });
      latest = offer;
      return reply(res, 201, offer);
    } catch {
      return reply(res, 400, { error: "JSON inválido." });
    }
  }
  return reply(res, 404, { error: "Rota não encontrada." });
}).listen(port, "127.0.0.1", () => {
  console.log("API de demonstração em http://127.0.0.1:" + port);
});
