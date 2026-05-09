import { Localidade } from '../models/Localidade.js';
import { Previsao } from '../models/Previsao.js';
import { AppError } from '../utils/errors.js';

const TOLERANCE = 0.0001;

function formatDateISO(d) {
  if (typeof d === 'string') return d.slice(0, 10);
  const dt = new Date(d);
  return dt.toISOString().slice(0, 10);
}

async function findLocalidade(latitude, longitude) {
  let loc = await Localidade.findOne({
    latitude,
    longitude,
  });
  if (loc) return loc;

  const all = await Localidade.find();
  loc =
    all.find(
      (l) =>
        Math.abs(l.latitude - latitude) < TOLERANCE &&
        Math.abs(l.longitude - longitude) < TOLERANCE
    ) || null;
  return loc;
}

function calcularModaCondicao(previsoes) {
  const contagem = new Map();
  for (const p of previsoes) {
    contagem.set(p.condicao, (contagem.get(p.condicao) || 0) + 1);
  }
  let moda = null;
  let maxCount = 0;
  for (const [k, v] of contagem.entries()) {
    if (v > maxCount) {
      maxCount = v;
      moda = k;
    }
  }
  if (moda == null && previsoes.length > 0) moda = previsoes[0].condicao;
  return moda != null ? moda : 'Nublado';
}

export async function getPrevisaoPorLocalizacaoEData(latitude, longitude, data) {
  if (latitude < -90 || latitude > 90) {
    throw new AppError('Latitude deve estar entre -90 e 90', 400);
  }
  if (longitude < -180 || longitude > 180) {
    throw new AppError('Longitude deve estar entre -180 e 180', 400);
  }

  const localidade = await findLocalidade(latitude, longitude);
  if (!localidade) {
    throw new AppError(
      `Localidade não encontrada para as coordenadas fornecidas: ${latitude}, ${longitude}`,
      400
    );
  }

  const nomeLocalidade =
    localidade.nome != null ? localidade.nome : `(${latitude.toFixed(6)}, ${longitude.toFixed(6)})`;

  const dataStr = formatDateISO(data);

  const previsaoExata = await Previsao.findOne({
    localidadeId: localidade.id,
    dataDia: dataStr,
  });

  if (previsaoExata) {
    return {
      condicao: previsaoExata.condicao,
      temperatura: previsaoExata.temperatura,
      data: dataStr,
      localidade: nomeLocalidade,
    };
  }

  const ultimasPrevisoes = await Previsao.find({ localidadeId: localidade.id }).sort({
    dataDia: -1,
  });

  if (ultimasPrevisoes.length < 5) {
    throw new AppError(
      `Não foram encontradas previsões suficientes. Encontradas ${ultimasPrevisoes.length} de 5.`,
      400
    );
  }

  const ultimos5Dias = ultimasPrevisoes.slice(0, Math.min(5, ultimasPrevisoes.length));
  const temperaturaMedia =
    ultimos5Dias.reduce((s, p) => s + p.temperatura, 0) / ultimos5Dias.length;
  const condicaoModa = calcularModaCondicao(ultimos5Dias);

  return {
    condicao: condicaoModa,
    temperatura: temperaturaMedia,
    data: dataStr,
    localidade: nomeLocalidade,
  };
}
