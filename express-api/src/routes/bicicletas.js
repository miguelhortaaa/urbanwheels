import { Router } from 'express';
import * as bicicletaService from '../services/bicicletaService.js';

const router = Router();

router.get('/', async (req, res, next) => {
  try {
    const estado = req.query.estado || undefined;
    const list = await bicicletaService.getAllBicicletas(estado);
    res.json(list);
  } catch (e) {
    next(e);
  }
});

router.get('/:id', async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    const dto = await bicicletaService.getBicicletaById(id);
    res.json(dto);
  } catch (e) {
    next(e);
  }
});

router.post('/', async (req, res, next) => {
  try {
    const saved = await bicicletaService.createBicicleta(req.body);
    res.json(saved);
  } catch (e) {
    next(e);
  }
});

router.patch('/:id/estado', async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    const novoEstado = req.query.novoEstado;
    const updated = await bicicletaService.changeEstado(id, novoEstado);
    res.json(updated);
  } catch (e) {
    next(e);
  }
});

router.patch('/:id/mover', async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    const estacaoId =
      req.query.estacaoId === undefined || req.query.estacaoId === ''
        ? null
        : Number(req.query.estacaoId);
    const moved = await bicicletaService.moverBicicleta(id, estacaoId);
    res.json(moved);
  } catch (e) {
    next(e);
  }
});

router.patch('/:id/reservar', async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    const dto = await bicicletaService.reservarBicicleta(id);
    res.json(dto);
  } catch (e) {
    next(e);
  }
});

router.patch('/:id/cancelar', async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    const dto = await bicicletaService.cancelarReserva(id);
    res.json(dto);
  } catch (e) {
    next(e);
  }
});

export default router;
