// SPDX-FileCopyrightText: 2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.cost

import spock.lang.Specification
import spock.lang.Unroll

class CostReportSpec extends Specification {

    // Recommendation messages use String.format, so the decimal separator follows the default locale.
    private Locale savedFormatLocale

    def setup() {
        savedFormatLocale = Locale.getDefault(Locale.Category.FORMAT)
        Locale.setDefault(Locale.Category.FORMAT, Locale.US)
    }

    def cleanup() {
        Locale.setDefault(Locale.Category.FORMAT, savedFormatLocale)
    }

    @Unroll
    def "extractLabelValue reads '#key' from '#labels'"() {
        expect:
        CostReport.extractLabelValue(labels, key) == expected

        where:
        labels                                   | key             | expected
        'aws team=core project=web'              | 'team'          | 'core'
        'aws team=core project=web'              | 'project'       | 'web'
        'aws team=core'                          | 'project'       | null
        ''                                       | 'team'          | null
        null                                     | 'team'          | null
        'instance-type=m5.xlarge'                | 'instance-type' | 'm5.xlarge'
        'a.b=dot'                                | 'a.b'           | 'dot'
        'axb=wrong'                              | 'a.b'           | null
    }

    def "instanceType falls back to m5.large"() {
        expect:
        CostReport.instanceType('instance-type=c5.large') == 'c5.large'
        CostReport.instanceType('linux') == 'm5.large'
        CostReport.instanceType(null) == 'm5.large'
    }

    def "isSpot recognises spot and preemptible labels"() {
        expect:
        CostReport.isSpot('linux spot')
        CostReport.isSpot('gce preemptible')
        !CostReport.isSpot('linux')
        !CostReport.isSpot(null)
    }

    def "totalCosts projects summed hourly cost"() {
        when:
        Map<String, Double> totals = CostReport.totalCosts([
            AWS: [totalCost: 1.5d], GCP: [totalCost: 0.5d]
        ] as Map<String, Object>)

        then:
        totals == [hourly: 2.0d, daily: 48.0d, monthly: 1440.0d, yearly: 17280.0d]
    }

    def "savings sums each category and the monthly total"() {
        when:
        Map<String, Double> savings = CostReport.savings(
            [[hourlyCost: 0.2d]] as List<Map<String, Object>>,
            [[currentCost: 1.0d, spotCost: 0.4d]] as List<Map<String, Object>>,
            [[currentCost: 0.5d, newCost: 0.25d]] as List<Map<String, Object>>)

        then:
        Math.abs(savings.idleAgents - 0.2d) < 1e-9
        Math.abs(savings.spotInstances - 0.6d) < 1e-9
        Math.abs(savings.rightsizing - 0.25d) < 1e-9
        Math.abs(savings.total - 1.05d) < 1e-9
        Math.abs(savings.monthlyTotal - 1.05d * 720.0d) < 1e-9
    }

    def "recommendations follow savings and fleet size"() {
        given:
        List instances = (1..11).collect { [name: "i${it}"] }

        when:
        List<Map<String, Object>> recs = CostReport.recommendations([
            savings: [idleAgents: 0.5d, spotInstances: 0.0d, rightsizing: 1.234d],
            providers: [AWS: [instances: instances], GCP: [instances: []]]
        ] as Map<String, Object>)

        then:
        recs*.type == ['IDLE_AGENTS', 'RIGHTSIZING', 'RESERVED_INSTANCES']
        recs*.priority == ['HIGH', 'MEDIUM', 'LOW']
        recs[0].message.toString() == 'Terminate idle agents to save $0.50/hour'
        recs[1].message.toString() == 'Rightsize underutilized instances to save $1.23/hour'
        recs[2].message.toString() == 'Consider reserved instances for AWS to save up to 40%'
    }

    def "plannedActions keeps idle, spot, rightsize order and per-action savings"() {
        when:
        List<Map<String, Object>> actions = CostReport.plannedActions(
            [[name: 'idle', provider: 'AWS', idleMinutes: 45, hourlyCost: 0.192d]] as List<Map<String, Object>>,
            [[agent: 'busy', provider: 'AWS', currentCost: 0.192d, spotCost: 0.1152d]] as List<Map<String, Object>>,
            [[agent: 'slow', provider: 'AWS', currentType: 'm5.large', recommendedType: 'm5.medium',
              currentCost: 0.096d, newCost: 0.05d]] as List<Map<String, Object>>)

        then:
        actions*.type == ['TERMINATE_IDLE', 'CONVERT_TO_SPOT', 'RIGHTSIZE_INSTANCE']
        actions*.agent == ['idle', 'busy', 'slow']
        actions[0] == [type: 'TERMINATE_IDLE', agent: 'idle', provider: 'AWS', idleTime: 45,
                       hourlyCost: 0.192d, savingsPerHour: 0.192d]
        Math.abs((actions[1].savingsPerHour as double) - 0.0768d) < 1e-9
        actions[2].recommendedType == 'm5.medium'
        Math.abs((actions[2].savingsPerHour as double) - 0.046d) < 1e-9
    }

    def "evaluateBudgets reports usage and alert levels"() {
        when:
        Map<String, Object> result = CostReport.evaluateBudgets(
            [total: 100.0d, 'team:a': 100.0d, 'team:b': 0.0d, 'team:c': 0.0d, 'team:d': 100.0d],
            [total: 95.0d, 'team:a': 80.0d, 'team:b': 5.0d, 'team:d': 10.0d])
        Map status = result.budgetStatus as Map
        List alerts = result.alerts as List

        then:
        status.total == [budget: 100.0d, spent: 95.0d, remaining: 5.0d, percentUsed: 95.0d]
        status['team:b'].percentUsed == 100.0d
        status['team:c'].percentUsed == 0.0d
        status['team:d'].percentUsed == 10.0d
        alerts*.category == ['total', 'team:a', 'team:b']
        alerts*.severity == ['HIGH', 'MEDIUM', 'HIGH']
        alerts[1].message.toString() == 'Budget warning: team:a has used 80.0% of monthly budget'
    }
}
