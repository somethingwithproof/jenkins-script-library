// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.cost

import com.cloudbees.groovy.cps.NonCPS
import groovy.transform.CompileStatic

/**
 * Cost arithmetic and report shaping for {@link CloudCostOptimizer}.
 *
 * Everything here works on plain maps, lists and label strings, so it runs without a
 * Jenkins controller. The optimizer gathers the data from Jenkins and passes it in.
 */
@CompileStatic
final class CostReport {

    static final String DEFAULT_INSTANCE_TYPE = 'm5.large'

    private CostReport() {
    }

    /**
     * Returns the value of {@code key=value} in a label string, or null when absent.
     */
    @NonCPS
    static String extractLabelValue(String labels, String key) {
        if (!labels) {
            return null
        }
        def matcher = (labels =~ /${java.util.regex.Pattern.quote(key)}=([^\s]+)/)
        return matcher.find() ? matcher.group(1) : null
    }

    /**
     * Returns the instance type named by an {@code instance-type=} label, or the default.
     */
    @NonCPS
    static String instanceType(String labels) {
        return extractLabelValue(labels ?: '', 'instance-type') ?: DEFAULT_INSTANCE_TYPE
    }

    /**
     * True when the labels mark a spot or preemptible instance.
     */
    @NonCPS
    static boolean isSpot(String labels) {
        String value = labels ?: ''
        return value.contains('spot') || value.contains('preemptible')
    }

    /**
     * Sums hourly cost across provider results and projects it to day, month and year.
     */
    @NonCPS
    static Map<String, Double> totalCosts(Map<String, Object> providersMap) {
        double hourly = 0.0d

        providersMap.each { String name, Object providerObj ->
            Map<String, Object> provider = (Map<String, Object>) providerObj
            hourly += ((Number) provider.totalCost).doubleValue()
        }

        double daily = hourly * 24.0d
        double monthly = daily * 30.0d
        double yearly = monthly * 12.0d

        return [
            hourly: hourly,
            daily: daily,
            monthly: monthly,
            yearly: yearly
        ]
    }

    /**
     * Totals the hourly savings of idle agents, spot conversions and rightsizing.
     */
    @NonCPS
    static Map<String, Double> savings(List<Map<String, Object>> idleAgents,
                                       List<Map<String, Object>> spotOpportunities,
                                       List<Map<String, Object>> rightsizeOpportunities) {
        double idleAgentsSavings = 0.0d
        double spotSavings = 0.0d
        double rightsizingSavings = 0.0d

        idleAgents.each { Map<String, Object> agent ->
            idleAgentsSavings += ((Number) agent.hourlyCost).doubleValue()
        }

        spotOpportunities.each { Map<String, Object> opp ->
            spotSavings += ((Number) opp.currentCost).doubleValue() - ((Number) opp.spotCost).doubleValue()
        }

        rightsizeOpportunities.each { Map<String, Object> opp ->
            rightsizingSavings += ((Number) opp.currentCost).doubleValue() - ((Number) opp.newCost).doubleValue()
        }

        double total = idleAgentsSavings + spotSavings + rightsizingSavings
        return [
            idleAgents: idleAgentsSavings,
            spotInstances: spotSavings,
            rightsizing: rightsizingSavings,
            total: total,
            monthlyTotal: total * 24.0d * 30.0d
        ]
    }

    /**
     * Builds recommendations from the savings and provider sections of an analysis.
     */
    @NonCPS
    static List<Map<String, Object>> recommendations(Map<String, Object> analysis) {
        List<Map<String, Object>> recommendations = []
        Map<String, Double> savings = (Map<String, Double>) analysis.savings

        double idleSavings = savings.idleAgents ?: 0.0d
        if (idleSavings > 0.0d) {
            recommendations.add([
                type: 'IDLE_AGENTS',
                priority: 'HIGH',
                message: "Terminate idle agents to save \$${String.format('%.2f', idleSavings)}/hour",
                impact: 'Immediate cost reduction with no impact on active builds'
            ] as Map<String, Object>)
        }

        double spotSavings = savings.spotInstances ?: 0.0d
        if (spotSavings > 0.0d) {
            recommendations.add([
                type: 'SPOT_INSTANCES',
                priority: 'MEDIUM',
                message: "Convert to spot instances to save \$${String.format('%.2f', spotSavings)}/hour",
                impact: 'Significant savings with minimal risk for non-critical workloads'
            ] as Map<String, Object>)
        }

        double rightsizeSavings = savings.rightsizing ?: 0.0d
        if (rightsizeSavings > 0.0d) {
            recommendations.add([
                type: 'RIGHTSIZING',
                priority: 'MEDIUM',
                message: "Rightsize underutilized instances to save \$${String.format('%.2f', rightsizeSavings)}/hour",
                impact: 'Optimize resource allocation based on actual usage'
            ] as Map<String, Object>)
        }

        Map<String, Object> providersMap = (Map<String, Object>) analysis.providers
        providersMap?.each { String name, Object providerObj ->
            Map<String, Object> provider = (Map<String, Object>) providerObj
            List instances = (List) provider.instances
            if (instances != null && instances.size() > 10) {
                recommendations.add([
                    type: 'RESERVED_INSTANCES',
                    priority: 'LOW',
                    message: "Consider reserved instances for ${name} to save up to 40%",
                    impact: 'Long-term savings for predictable workloads'
                ] as Map<String, Object>)
            }
        }

        return recommendations
    }

    /**
     * Turns idle agents, spot opportunities and rightsizing opportunities into planned actions,
     * in that order. Each action carries its hourly saving as {@code savingsPerHour}.
     */
    @NonCPS
    static List<Map<String, Object>> plannedActions(List<Map<String, Object>> idleAgents,
                                                    List<Map<String, Object>> spotOpportunities,
                                                    List<Map<String, Object>> rightsizeOpportunities) {
        List<Map<String, Object>> actions = []

        idleAgents.each { Map<String, Object> agent ->
            double hourlyCost = ((Number) agent.hourlyCost).doubleValue()
            actions.add([
                type: 'TERMINATE_IDLE',
                agent: agent.name as String,
                provider: agent.provider,
                idleTime: agent.idleMinutes,
                hourlyCost: hourlyCost,
                savingsPerHour: hourlyCost
            ] as Map<String, Object>)
        }

        spotOpportunities.each { Map<String, Object> opp ->
            double currentCost = ((Number) opp.currentCost).doubleValue()
            double spotCost = ((Number) opp.spotCost).doubleValue()
            actions.add([
                type: 'CONVERT_TO_SPOT',
                agent: opp.agent,
                provider: opp.provider,
                currentCost: currentCost,
                spotCost: spotCost,
                savingsPerHour: currentCost - spotCost
            ] as Map<String, Object>)
        }

        rightsizeOpportunities.each { Map<String, Object> opp ->
            double currentCost = ((Number) opp.currentCost).doubleValue()
            double newCost = ((Number) opp.newCost).doubleValue()
            actions.add([
                type: 'RIGHTSIZE_INSTANCE',
                provider: opp.provider,
                agent: opp.agent,
                currentType: opp.currentType,
                recommendedType: opp.recommendedType,
                currentCost: currentCost,
                newCost: newCost,
                savingsPerHour: currentCost - newCost
            ] as Map<String, Object>)
        }

        return actions
    }

    /**
     * Compares monthly spend with each budget. Returns {@code budgetStatus} per category and
     * {@code alerts} at 75% (MEDIUM) and 90% (HIGH) of budget. A zero budget with any spend
     * counts as 100% used.
     */
    @NonCPS
    static Map<String, Object> evaluateBudgets(Map<String, Double> budgets, Map<String, Double> currentCosts) {
        Map<String, Map<String, Double>> budgetStatus = [:]
        List<Map<String, Object>> alerts = []

        budgets.each { String category, Double budgetVal ->
            double budget = budgetVal != null ? budgetVal.doubleValue() : 0.0d
            double spent = currentCosts[category] != null ? currentCosts[category].doubleValue() : 0.0d
            double percentUsed = budget > 0.0d
                    ? Math.round((spent / budget * 100.0d) * 100.0d) / 100.0d
                    : (spent > 0.0d ? 100.0d : 0.0d)

            budgetStatus.put(category, [
                budget: budget,
                spent: spent,
                remaining: budget - spent,
                percentUsed: percentUsed
            ])

            if (percentUsed >= 90.0d) {
                alerts.add([
                    severity: 'HIGH',
                    category: category,
                    message: "Budget alert: ${category} has used ${percentUsed}% of monthly budget"
                ] as Map<String, Object>)
            } else if (percentUsed >= 75.0d) {
                alerts.add([
                    severity: 'MEDIUM',
                    category: category,
                    message: "Budget warning: ${category} has used ${percentUsed}% of monthly budget"
                ] as Map<String, Object>)
            }
        }

        return [budgetStatus: budgetStatus, alerts: alerts] as Map<String, Object>
    }
}
