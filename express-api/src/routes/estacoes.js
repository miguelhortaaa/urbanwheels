import { Router } from 'express';
import * as estacaoService from '../services/estacaoService.js';

const router = Router();

router.get('/', async (req, res, next) => {
  try {
    const list = await estacaoService.getAllEstacoes();
    res.json(list);
  } catch (e) {
    next(e);
  }
});

router.get('/:id', async (req, res, next) => {
  try {
    const dto = await estacaoService.getEstacaoById(Number(req.params.id));
    res.json(dto);
  } catch (e) {
    next(e);
  }
});

router.post('/', async (req, res, next) => {
  try {
    const saved = await estacaoService.createEstacao(req.body);
    res.json(saved);
  } catch (e) {
    next(e);
  }
});

export default router;
