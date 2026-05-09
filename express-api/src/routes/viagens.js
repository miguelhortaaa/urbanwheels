import { Router } from 'express';
import * as viagemService from '../services/viagemService.js';
import * as reservaService from '../services/reservaService.js';

const router = Router();

router.post('/levantar', async (req, res, next) => {
  try {
    const dto = await viagemService.levantarBicicleta(
      Number(req.query.clienteId),
      Number(req.query.bicicletaId),
      Number(req.query.estacaoId)
    );
    res.json(dto);
  } catch (e) {
    next(e);
  }
});

router.post('/entregar', async (req, res, next) => {
  try {
    const dto = await viagemService.entregarBicicleta(
      Number(req.query.clienteId),
      Number(req.query.estacaoDestinoId)
    );
    res.json(dto);
  } catch (e) {
    next(e);
  }
});

router.get('/', async (req, res, next) => {
  try {
    const viagens = await viagemService.listarViagens();
    res.json(viagens);
  } catch (e) {
    next(e);
  }
});

router.get('/cliente/:clienteId', async (req, res, next) => {
  try {
    const list = await viagemService.listarViagensPorCliente(Number(req.params.clienteId));
    res.json(list);
  } catch (e) {
    next(e);
  }
});

router.get('/estacoes', async (req, res, next) => {
  try {
    const list = await viagemService.listarViagensPorEstacoes(
      Number(req.query.origemId),
      Number(req.query.destinoId)
    );
    res.json(list);
  } catch (e) {
    next(e);
  }
});

router.post('/reservar', async (req, res, next) => {
  try {
    const dto = await viagemService.reservarBicicleta(
      Number(req.query.clienteId),
      Number(req.query.bicicletaId),
      Number(req.query.estacaoId)
    );
    res.json(dto);
  } catch (e) {
    next(e);
  }
});

router.post('/cancelar-reserva', async (req, res, next) => {
  try {
    await viagemService.cancelarReserva(Number(req.query.clienteId));
    res.json('Reserva cancelada com sucesso.');
  } catch (e) {
    next(e);
  }
});

router.get('/reservas/ativa', async (req, res, next) => {
  try {
    const dto = await reservaService.getReservaAtiva(Number(req.query.clienteId));
    res.json(dto);
  } catch (e) {
    next(e);
  }
});

router.get('/viagens/ativas', async (req, res, next) => {
  try {
    const list = await viagemService.getViagensAtivas(Number(req.query.clienteId));
    res.json(list);
  } catch (e) {
    next(e);
  }
});

router.get('/:id', async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    const dto = await viagemService.getViagemById(id);
    res.json(dto);
  } catch (e) {
    next(e);
  }
});

export default router;
