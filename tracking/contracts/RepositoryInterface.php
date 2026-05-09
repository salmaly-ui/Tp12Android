<?php
namespace Contracts;

interface RepositoryInterface {
    public function save($entity);
    public function findAll();
}