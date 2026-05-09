import { Viagem } from '../models/Viagem.js';
import { Cliente } from '../models/Cliente.js';
import { Bicicleta } from '../models/Bicicleta.js';
import { Estacao } from '../models/Estacao.js';
import { AppError } from '../utils/errors.js';
import { getNextSequence } from '../utils/sequence.js';
import * as reservaService from './reservaService.js';
import * as estacaoService from './estacaoService.js';

function mapToDto(v) {
  return {
    id: v.id,
    inicioViagem: v.inicioViagem,
    fimViagem: v.fimViagem,
    clienteId: v.clienteId,
    bicicletaId: v.bicicletaId,
    estacaoOrigemId: v.estacaoOrigemId,
    estacaoDestinoId: v.estacaoDestinoId,
  };
}

export async function levantarBicicleta(clienteId, bicicletaId, estacaoId) {
  const cliente = await Cliente.findOne({ id: clienteId });
  if (!cliente) throw new AppError(`Utilizador com id ${clienteId} não encontrado.`, 404);

  const viagensEmCurso = await Viagem.find({ clienteId, fimViagem: null });
  if (viagensEmCurso.length > 0) {
    throw new AppError(`O cliente ${clienteId} já tem uma viagem em curso.`, 400);
  }

  const bicicleta = await Bicicleta.findOne({ id: bicicletaId });
  if (!bicicleta) throw new AppError(`Bicicleta com id ${bicicletaId} não encontrada.`, 404);

  const clienteTemReserva = await reservaService.clienteTemReservaAtiva(clienteId);

  if (clienteTemReserva) {
    const bicicletaReservadaId = await reservaService.getBicicletaReservadaPorCliente(clienteId);
    if (bicicletaId !== bicicletaReservadaId) {
      throw new AppError(
        `O cliente ${clienteId} tem uma reserva ativa da bicicleta ${bicicletaReservadaId}. Deve cancelar a reserva ou levantar a bicicleta reservada antes de levantar outra.`,
        400
      );
    }
    if (bicicleta.estado !== 'RESERVADA') {
      throw new AppError(
        `A bicicleta ${bicicletaId} está reservada pelo cliente, mas não está no estado RESERVADA.`,
        400
      );
    }
    const pode = await reservaService.podeLevantarBicicleta(clienteId, bicicletaId);
    if (!pode) {
      throw new AppError(`A bicicleta ${bicicletaId} não está reservada por este cliente.`, 400);
    }
  } else {
    throw new AppError(
      `A bicicleta ${bicicletaId} não está reservada. A bicicleta precisa estar reservada para poder ser levantada.`,
      400
    );
  }

  const estacao = await Estacao.findOne({ id: estacaoId });
  if (!estacao) throw new AppError(`Estação com id ${estacaoId} não encontrada.`, 404);

  if (bicicleta.estacaoAssociadaId == null || bicicleta.estacaoAssociadaId !== estacaoId) {
    throw new AppError(`A bicicleta ${bicicletaId} não está na estação ${estacaoId}`, 400);
  }

  await reservaService.removerReservaAoLevantar(bicicletaId);
  bicicleta.estado = 'EM_USO';
  bicicleta.estacaoAssociadaId = null;

  const viagem = await Viagem.create({
    id: await getNextSequence('viagem'),
    inicioViagem: new Date(),
    fimViagem: null,
    clienteId,
    bicicletaId,
    estacaoOrigemId: estacaoId,
    estacaoDestinoId: null,
  });

  await bicicleta.save();
  return mapToDto(viagem);
}

export async function entregarBicicleta(clienteId, estacaoDestinoId) {
  const cliente = await Cliente.findOne({ id: clienteId });
  if (!cliente) throw new AppError(`Utilizador com id ${clienteId} não encontrado.`, 404);

  const viagensEmCurso = await Viagem.find({ clienteId, fimViagem: null });
  if (viagensEmCurso.length === 0) {
    throw new AppError(`O cliente ${clienteId} não tem nenhuma viagem em curso.`, 400);
  }

  const viagem = viagensEmCurso[0];
  const bicicleta = await Bicicleta.findOne({ id: viagem.bicicletaId });
  if (!bicicleta) throw new AppError(`Bicicleta com id ${viagem.bicicletaId} não encontrada.`, 404);

  const estacaoDestino = await Estacao.findOne({ id: estacaoDestinoId });
  if (!estacaoDestino) {
    throw new AppError(`Estação com id ${estacaoDestinoId} não encontrada.`, 404);
  }

  const bicicletasNaEstacao = await estacaoService.countBicicletasNaEstacao(estacaoDestinoId);
  if (bicicletasNaEstacao >= estacaoDestino.capacidadeMaxima) {
    throw new AppError(
      `Não é possível entregar a bicicleta na estação ${estacaoDestino.nome}. Capacidade máxima atingida.`,
      400
    );
  }

  viagem.fimViagem = new Date();
  viagem.estacaoDestinoId = estacaoDestinoId;
  bicicleta.estado = 'DISPONIVEL';
  bicicleta.estacaoAssociadaId = estacaoDestinoId;

  await viagem.save();
  await bicicleta.save();
  return mapToDto(viagem);
}

export async function listarViagens() {
  const list = await Viagem.find().sort({ id: 1 });
  return list.map(mapToDto);
}

export async function getViagemById(id) {
  const v = await Viagem.findOne({ id });
  if (!v) throw new AppError(`Viagem com id ${id} não encontrada.`, 400);
  return mapToDto(v);
}

export async function listarViagensPorCliente(clienteId) {
  const cliente = await Cliente.findOne({ id: clienteId });
  if (!cliente) throw new AppError(`Utilizador com id ${clienteId} não encontrado.`, 404);
  const list = await Viagem.find({ clienteId }).sort({ id: 1 });
  return list.map(mapToDto);
}

export async function listarViagensPorEstacoes(origemId, destinoId) {
  const origem = await Estacao.findOne({ id: origemId });
  if (!origem) throw new AppError(`Estação com id ${origemId} não encontrada.`, 404);
  const destino = await Estacao.findOne({ id: destinoId });
  if (!destino) throw new AppError(`Estação com id ${destinoId} não encontrada.`, 404);

  const list = await Viagem.find({
    estacaoOrigemId: origemId,
    estacaoDestinoId: destinoId,
  }).sort({ id: 1 });
  return list.map(mapToDto);
}

export async function reservarBicicleta(clienteId, bicicletaId, estacaoId) {
  return reservaService.reservarBicicleta(clienteId, bicicletaId, estacaoId);
}

export async function cancelarReserva(clienteId) {
  await reservaService.cancelarReserva(clienteId);
}

export async function getViagensAtivas(clienteId) {
  const cliente = await Cliente.findOne({ id: clienteId });
  if (!cliente) throw new AppError(`Utilizador com id ${clienteId} não encontrado.`, 404);
  const list = await Viagem.find({ clienteId, fimViagem: null }).sort({ id: 1 });
  return list.map(mapToDto);
}
