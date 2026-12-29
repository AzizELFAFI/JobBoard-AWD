<?php

declare(strict_types=1);

namespace App\Repository;

use App\Entity\Job;
use Doctrine\Bundle\DoctrineBundle\Repository\ServiceEntityRepository;
use Doctrine\Persistence\ManagerRegistry;

final class JobRepository extends ServiceEntityRepository
{
    public function __construct(ManagerRegistry $registry)
    {
        parent::__construct($registry, Job::class);
    }

    /** @return list<Job> */
    public function findPublished(string $query = ''): array
    {
        $jobs = $this->createQueryBuilder('j')
            ->join('j.company', 'company')
            ->addSelect('company')
            ->andWhere('j.published = true')
            ->orderBy('j.createdAt', 'DESC');

        $query = trim($query);
        if ($query !== '') {
            $jobs->andWhere($jobs->expr()->orX(
                "LOWER(j.title) LIKE :query ESCAPE '!'",
                "LOWER(j.description) LIKE :query ESCAPE '!'",
                "LOWER(j.location) LIKE :query ESCAPE '!'",
                "LOWER(company.name) LIKE :query ESCAPE '!'",
            ))->setParameter('query', '%'.strtr(strtolower($query), ['!' => '!!', '%' => '!%', '_' => '!_']).'%');
        }

        return $jobs->getQuery()->getResult();
    }
}
